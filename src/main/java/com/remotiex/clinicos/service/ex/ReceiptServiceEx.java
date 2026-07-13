package com.remotiex.clinicos.service.ex;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.enumeration.MessageChannel;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import com.remotiex.clinicos.domain.enumeration.ReceiptDelivery;
import com.remotiex.clinicos.repository.ClinicMessageRepository;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.ReceiptRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicMessageSearchRepository;
import com.remotiex.clinicos.repository.search.ReceiptSearchRepository;
import com.remotiex.clinicos.service.ex.dto.PublicReceiptDtoEx;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Payment receipts — the killer feature (FR-56–59).
 *
 * <p><b>System-sent, never tap-to-send.</b> {@link #issueFor} is called from the payment path, not from
 * a button: the receptionist is the party being audited, so she cannot choose whether the patient is
 * told what was recorded. The {@code ReceiptDelivery} enum has no tap-to-send value — the model itself
 * forbids it.
 *
 * <p>A correction never overwrites: it issues a NEW version of the SAME receipt number, linked back via
 * {@code supersedesReceipt}, and re-sends it (FR-59). Every version is retained.
 */
@Service
@Transactional
public class ReceiptServiceEx {

    private final ReceiptRepositoryEx receiptRepositoryEx;
    private final BookingLineRepositoryEx bookingLineRepositoryEx;
    private final ClinicMessageRepository clinicMessageRepository;
    private final ReceiptSearchRepository receiptSearchRepository;
    private final ClinicMessageSearchRepository clinicMessageSearchRepository;
    private final MessageSenderEx messageSender;
    private final AfterCommitExecutorEx afterCommit;
    private final ObjectMapper objectMapper;

    public ReceiptServiceEx(
        ReceiptRepositoryEx receiptRepositoryEx,
        BookingLineRepositoryEx bookingLineRepositoryEx,
        ClinicMessageRepository clinicMessageRepository,
        ReceiptSearchRepository receiptSearchRepository,
        ClinicMessageSearchRepository clinicMessageSearchRepository,
        MessageSenderEx messageSender,
        AfterCommitExecutorEx afterCommit,
        ObjectMapper objectMapper
    ) {
        this.receiptRepositoryEx = receiptRepositoryEx;
        this.bookingLineRepositoryEx = bookingLineRepositoryEx;
        this.clinicMessageRepository = clinicMessageRepository;
        this.receiptSearchRepository = receiptSearchRepository;
        this.clinicMessageSearchRepository = clinicMessageSearchRepository;
        this.messageSender = messageSender;
        this.afterCommit = afterCommit;
        this.objectMapper = objectMapper;
    }

    /** First receipt for a payment. Number = next in this clinic's sequence, version 1. */
    public Receipt issueFor(Payment payment) {
        long receiptNo = receiptRepositoryEx
            .findFirstByClinic_IdOrderByReceiptNoDesc(payment.getClinic().getId())
            .map(r -> r.getReceiptNo() + 1)
            .orElse(1L);
        return write(payment, receiptNo, 1, null, payment.getAmount());
    }

    /**
     * FR-59: the payment changed — re-issue the SAME receipt number at the next version and re-send it.
     * The superseded version is kept.
     */
    public Receipt supersede(Payment payment, BigDecimal correctedAmount) {
        Receipt current = receiptRepositoryEx
            .findFirstByPayment_IdOrderByVersionDesc(payment.getId())
            .orElseThrow(() -> new IllegalStateException("Payment " + payment.getId() + " has no receipt to correct"));
        return write(payment, current.getReceiptNo(), current.getVersion() + 1, current, correctedAmount);
    }

    /** What the patient sees at the public link. No auth — the token is the credential. */
    @Transactional(readOnly = true)
    public PublicReceiptDtoEx publicView(String token) {
        Receipt receipt = receiptRepositoryEx
            .findOneByPublicToken(token)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt not found"));
        boolean superseded = receiptRepositoryEx
            .findFirstByPayment_IdOrderByVersionDesc(receipt.getPayment().getId())
            .map(latest -> !latest.getId().equals(receipt.getId()))
            .orElse(false);
        return new PublicReceiptDtoEx(
            receipt.getReceiptNo(),
            receipt.getVersion(),
            receipt.getClinic() != null ? receipt.getClinic().getName() : null,
            receipt.getAmount(),
            receipt.getLinesJson(),
            receipt.getDeliveredAt(),
            superseded
        );
    }

    private Receipt write(Payment payment, long receiptNo, int version, Receipt supersedes, BigDecimal amount) {
        Clinic clinic = payment.getClinic();
        Booking booking = payment.getBooking();

        ClinicMessage message = queueReceiptMessage(clinic, booking, receiptNo, amount);

        Receipt receipt = new Receipt()
            .clinic(clinic)
            .payment(payment)
            .receiptNo(receiptNo)
            .version(version)
            .supersedesReceipt(supersedes)
            .amount(amount)
            .linesJson(buildLinesJson(booking, amount))
            .publicToken(UUID.randomUUID().toString().replace("-", ""))
            // No tap-to-send value exists in this enum — receipts are always system-originated.
            .delivery(ReceiptDelivery.SMS)
            .deliveredAt(Instant.now())
            .message(message);
        receiptRepositoryEx.save(receipt);
        afterCommit.run(() -> receiptSearchRepository.index(receipt));
        return receipt;
    }

    /** Metered per FR-31: every outbound message is a row, whether or not a transport exists yet. */
    private ClinicMessage queueReceiptMessage(Clinic clinic, Booking booking, long receiptNo, BigDecimal amount) {
        String toPhone = booking != null && booking.getAccount() != null ? booking.getAccount().getPhone() : null;
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("receiptNo", receiptNo);
        params.put("amount", amount);

        ClinicMessage message = new ClinicMessage()
            .clinic(clinic)
            .booking(booking)
            .channel(MessageChannel.SMS)
            .purpose("receipt")
            .toPhone(toPhone)
            .templateKey("receipt.recorded")
            .paramsJson(toJson(params))
            .status(MessageStatus.COMPOSED)
            .cost(BigDecimal.ZERO);
        clinicMessageRepository.save(message);

        // Dispatch mutates status (QUEUED/SENT/FAILED). A transport failure must never roll back the
        // payment — the receipt row and the queued message survive for retry either way.
        messageSender.send(message);
        clinicMessageRepository.save(message);
        afterCommit.run(() -> clinicMessageSearchRepository.index(message));
        return message;
    }

    /** FR-57: official price → discount → paid, per service. This is what makes inflation visible. */
    private String buildLinesJson(Booking booking, BigDecimal paid) {
        List<Map<String, Object>> lines = new ArrayList<>();
        if (booking != null) {
            bookingLineRepositoryEx.findByBooking_IdOrderByIdAsc(booking.getId()).forEach(l -> {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("service", l.getServiceItem() != null ? l.getServiceItem().getNameAr() : null);
                line.put("price", l.getPriceAtTime());
                line.put("discount", l.getDiscount());
                line.put(
                    "net",
                    (l.getPriceAtTime() == null ? BigDecimal.ZERO : l.getPriceAtTime()).subtract(
                        l.getDiscount() == null ? BigDecimal.ZERO : l.getDiscount()
                    )
                );
                lines.add(line);
            });
        }
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("lines", lines);
        doc.put("paid", paid);
        return toJson(doc);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize receipt payload", e);
        }
    }
}

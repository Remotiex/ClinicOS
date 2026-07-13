package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.search.BookingLineSearchRepository;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.BookingLineDtoEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * What a visit costs. Lines are added at booking (the visit type) and mid-visit (FR-44), each with the
 * price FROZEN at the moment it was added — a later price-list change never rewrites an open bill.
 */
@Service
@Transactional
public class BillingServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    private final TenantContextEx tenant;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final BookingLineRepositoryEx bookingLineRepositoryEx;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final PaymentRepositoryEx paymentRepositoryEx;
    private final BookingLineSearchRepository bookingLineSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public BillingServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        BookingLineRepositoryEx bookingLineRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        BookingLineSearchRepository bookingLineSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.bookingLineRepositoryEx = bookingLineRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.bookingLineSearchRepository = bookingLineSearchRepository;
        this.afterCommit = afterCommit;
    }

    /** FR-44: add a service to an open visit. Rejected once the visit is closed. */
    public BillSummaryDtoEx addLine(Long clinicId, Long bookingId, AddBookingLineVM vm) {
        var actor = tenant.requireMember(clinicId, DESK);
        Booking booking = load(clinicId, bookingId);
        if (BookingStateMachineEx.isTerminal(booking.getState())) {
            throw new BadRequestAlertException("Cannot bill a closed visit", "bookingLine", "visitclosed");
        }

        // Offline idempotency.
        if (vm.getClientId() != null) {
            Optional<BookingLine> replay = bookingLineRepositoryEx.findOneByClientId(vm.getClientId());
            if (replay.isPresent()) {
                return summary(clinicId, bookingId);
            }
        }

        ServiceItem service = serviceItemRepositoryEx
            .findOneByIdAndClinic_Id(vm.getServiceItemId(), clinicId)
            .orElseThrow(() -> new BadRequestAlertException("Service not found in this clinic", "bookingLine", "invalidservice"));

        addLineInternal(booking, service, vm.getDiscount(), vm.getDiscountReason(), vm.getClientId(), actor.getUserProfile());
        return summary(clinicId, bookingId);
    }

    /**
     * Used by booking creation to bill the chosen visit type immediately, so the receptionist can quote
     * the price at booking time (FR-57 price transparency upstream).
     */
    public BookingLine addLineInternal(
        Booking booking,
        ServiceItem service,
        BigDecimal discount,
        String discountReason,
        java.util.UUID clientId,
        com.remotiex.clinicos.domain.UserProfile addedBy
    ) {
        BookingLine line = new BookingLine()
            .clinic(booking.getClinic())
            .booking(booking)
            .serviceItem(service)
            .priceAtTime(service.getPrice())
            .discount(discount != null ? discount : BigDecimal.ZERO)
            .discountReason(discountReason)
            .addedBy(addedBy)
            .clientId(clientId);
        bookingLineRepositoryEx.save(line);
        afterCommit.run(() -> bookingLineSearchRepository.index(line));
        return line;
    }

    /** Remove a line — only while nothing has been paid yet. */
    public BillSummaryDtoEx removeLine(Long clinicId, Long bookingId, Long lineId) {
        tenant.requireMember(clinicId, DESK);
        load(clinicId, bookingId);
        if (paymentRepositoryEx.totalPaidForBooking(bookingId).compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestAlertException(
                "This visit already has a payment — edit the payment instead (a corrected receipt is re-sent)",
                "bookingLine",
                "alreadypaid"
            );
        }
        BookingLine line = bookingLineRepositoryEx
            .findOneByIdAndClinic_Id(lineId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Line not found"));
        bookingLineRepositoryEx.delete(line);
        return summary(clinicId, bookingId);
    }

    /** The checkout screen: lines, total due, total paid, and what's left. */
    @Transactional(readOnly = true)
    public BillSummaryDtoEx summary(Long clinicId, Long bookingId) {
        tenant.requireMember(clinicId);
        load(clinicId, bookingId);
        List<BookingLineDtoEx> lines = bookingLineRepositoryEx
            .findByBooking_IdOrderByIdAsc(bookingId)
            .stream()
            .map(BillingServiceEx::toDto)
            .toList();
        BigDecimal due = lines.stream().map(BookingLineDtoEx::net).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paid = paymentRepositoryEx.totalPaidForBooking(bookingId);
        return new BillSummaryDtoEx(bookingId, lines, due, paid, due.subtract(paid));
    }

    /** Total due, for the payment/checkout path (no auth check — callers have already authorized). */
    public BigDecimal totalDue(Long bookingId) {
        return bookingLineRepositoryEx
            .findByBooking_IdOrderByIdAsc(bookingId)
            .stream()
            .map(BillingServiceEx::net)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Booking load(Long clinicId, Long bookingId) {
        return bookingRepositoryEx
            .findOneByIdAndClinic_Id(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private static BigDecimal net(BookingLine l) {
        BigDecimal price = l.getPriceAtTime() != null ? l.getPriceAtTime() : BigDecimal.ZERO;
        BigDecimal discount = l.getDiscount() != null ? l.getDiscount() : BigDecimal.ZERO;
        return price.subtract(discount);
    }

    private static BookingLineDtoEx toDto(BookingLine l) {
        ServiceItem s = l.getServiceItem();
        return new BookingLineDtoEx(
            l.getId(),
            s != null ? s.getId() : null,
            s != null ? s.getNameAr() : null,
            s != null ? s.getKind() : null,
            l.getPriceAtTime(),
            l.getDiscount(),
            l.getDiscountReason(),
            net(l)
        );
    }
}

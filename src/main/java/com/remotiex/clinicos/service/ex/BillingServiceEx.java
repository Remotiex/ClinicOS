package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx.BookingTotal;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx.PaidDtoEx;
import com.remotiex.clinicos.service.ex.dto.BookingLineDtoEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import com.remotiex.clinicos.web.rest.ex.vm.LinePriceVM;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * What a visit costs. Lines are added at booking (the visit type) and mid-visit (FR-44), each with the
 * price FROZEN at the moment it was added — a later price-list change never rewrites an open bill.
 */
@Service
@Transactional
public class BillingServiceEx {

    private static final MemberRole[] DESK_OR_DOCTOR = { MemberRole.OWNER, MemberRole.RECEPTIONIST, MemberRole.DOCTOR };

    private final TenantContextEx tenant;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final BookingLineRepositoryEx bookingLineRepositoryEx;
    private final ServiceItemRepositoryEx serviceItemRepositoryEx;
    private final PaymentRepositoryEx paymentRepositoryEx;
    private final AuditLogRecorderEx audit;
    private final CompensationAllocatorEx compensation;
    private final ProofStorageEx proofs;

    public BillingServiceEx(
        TenantContextEx tenant,
        BookingRepositoryEx bookingRepositoryEx,
        BookingLineRepositoryEx bookingLineRepositoryEx,
        ServiceItemRepositoryEx serviceItemRepositoryEx,
        PaymentRepositoryEx paymentRepositoryEx,
        AuditLogRecorderEx audit,
        CompensationAllocatorEx compensation,
        ProofStorageEx proofs
    ) {
        this.tenant = tenant;
        this.bookingRepositoryEx = bookingRepositoryEx;
        this.bookingLineRepositoryEx = bookingLineRepositoryEx;
        this.serviceItemRepositoryEx = serviceItemRepositoryEx;
        this.paymentRepositoryEx = paymentRepositoryEx;
        this.audit = audit;
        this.compensation = compensation;
        this.proofs = proofs;
    }

    /**
     * FR-44: add a service to an open visit. Rejected once the visit is closed. A doctor may do it too, on
     * their own patient's visit, but discounts stay with the desk.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED) // Reads after the lock must see what the last holder saved.
    public BillSummaryDtoEx addLine(Long clinicId, Long bookingId, AddBookingLineVM vm) {
        var actor = tenant.requireMember(clinicId, DESK_OR_DOCTOR);
        Booking booking = loadForChange(clinicId, bookingId, actor);
        if (actor.getRole() == MemberRole.DOCTOR && vm.getDiscount() != null && vm.getDiscount().signum() != 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner or a receptionist can give a discount");
        }

        // Offline idempotency.
        if (vm.getClientId() != null) {
            Optional<BookingLine> replay = bookingLineRepositoryEx.findOneByClientId(vm.getClientId());
            if (replay.isPresent()) {
                return summary(clinicId, bookingId);
            }
        }

        addFromPriceList(booking, vm, actor, "ADD");
        return summary(clinicId, bookingId);
    }

    /** Adds a service at its list price, for a caller that has locked the visit and checked who is asking. */
    BookingLine addFromPriceList(Booking booking, AddBookingLineVM vm, ClinicMember actor, String action) {
        boolean byDoctor = actor.getRole() == MemberRole.DOCTOR;
        ServiceItem service = serviceItemRepositoryEx
            .findOneByIdAndClinic_Id(vm.getServiceItemId(), booking.getClinic().getId())
            .filter(s -> !byDoctor || s.getDoctorMember() == null || s.getDoctorMember().getId().equals(actor.getId()))
            .orElseThrow(() -> new BadRequestAlertException("Service not found in this clinic", "bookingLine", "invalidservice"));

        requireValidDiscount(service.getPrice(), vm.getDiscount(), vm.getDiscountReason());

        BookingLine line = addLineInternal(
            booking,
            service,
            service.getPrice(),
            vm.getDiscount(),
            vm.getDiscountReason(),
            vm.getClientId(),
            actor.getUserProfile()
        );
        audit.record(booking.getClinic(), actor.getUserProfile(), "BookingLine", line.getId(), action, null, describe(line));
        return line;
    }

    /**
     * Charge another price than the price list's, higher or lower. Only the owner and the treating doctor may; the
     * receptionist has discounts. The bill and the receipt keep showing the list price next to it.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BillSummaryDtoEx setPrice(Long clinicId, Long bookingId, Long lineId, LinePriceVM vm) {
        ClinicMember actor = tenant.requireMember(clinicId, MemberRole.OWNER, MemberRole.DOCTOR);
        Booking booking = loadForChange(clinicId, bookingId, actor);
        if (hidesAmounts(booking, actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This doctor doesn't see what visits cost");
        }
        requireNothingPaid(bookingId);
        BookingLine line = loadLine(clinicId, bookingId, lineId);
        requireValidDiscount(vm.price(), line.getDiscount(), line.getDiscountReason());

        String before = describe(line);
        BigDecimal listPrice = line.getListPrice() != null ? line.getListPrice() : line.getPriceAtTime();
        boolean backToList = vm.price().compareTo(listPrice) == 0;
        line.setPriceAtTime(vm.price());
        line.setListPrice(backToList ? null : listPrice);
        line.setPriceReason(backToList ? null : vm.reason().trim());
        bookingLineRepositoryEx.save(line);
        audit.record(booking.getClinic(), actor.getUserProfile(), "BookingLine", lineId, "PRICE", before, describe(line));
        return summary(clinicId, bookingId);
    }

    /**
     * Used by booking creation to bill the chosen visit type immediately, so the receptionist can quote
     * the price at booking time (FR-57 price transparency upstream).
     *
     * @param price what this visit is charged for the service, frozen on the line
     */
    public BookingLine addLineInternal(
        Booking booking,
        ServiceItem service,
        BigDecimal price,
        BigDecimal discount,
        String discountReason,
        java.util.UUID clientId,
        com.remotiex.clinicos.domain.UserProfile addedBy
    ) {
        BookingLine line = new BookingLine()
            .clinic(booking.getClinic())
            .booking(booking)
            .serviceItem(service)
            .priceAtTime(price)
            .discount(discount != null ? discount : BigDecimal.ZERO)
            .discountReason(discountReason)
            .addedBy(addedBy)
            .clientId(clientId);
        bookingLineRepositoryEx.save(line);
        return line;
    }

    /** Remove a line — only while the visit is open and nothing has been paid yet. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BillSummaryDtoEx removeLine(Long clinicId, Long bookingId, Long lineId) {
        var actor = tenant.requireMember(clinicId, DESK_OR_DOCTOR);
        loadForChange(clinicId, bookingId, actor);
        requireNothingPaid(bookingId);
        BookingLine line = loadLine(clinicId, bookingId, lineId);
        audit.record(line.getClinic(), actor.getUserProfile(), "BookingLine", lineId, "REMOVE", describe(line), null);
        bookingLineRepositoryEx.delete(line);
        return summary(clinicId, bookingId);
    }

    /** The checkout screen: lines, total due, total paid, and what's left. */
    @Transactional(readOnly = true)
    public BillSummaryDtoEx summary(Long clinicId, Long bookingId) {
        ClinicMember caller = tenant.requireMember(clinicId);
        Booking booking = load(clinicId, bookingId);
        PatientProfile patient = booking.getProfile();
        String patientName = patient != null ? patient.getFullName() : null;
        List<BookingLineDtoEx> lines = bookingLineRepositoryEx
            .findByBooking_IdOrderByIdAsc(bookingId)
            .stream()
            .map(BillingServiceEx::toDto)
            .toList();
        if (hidesAmounts(booking, caller)) {
            List<BookingLineDtoEx> names = lines
                .stream()
                .map(l -> new BookingLineDtoEx(l.id(), l.serviceItemId(), l.serviceName(), l.kind(), null, null, null, null, null, null))
                .toList();
            return new BillSummaryDtoEx(bookingId, patientName, booking.getState(), names, null, null, null, true, List.of(), false);
        }
        BigDecimal due = lines.stream().map(BookingLineDtoEx::net).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paid = paymentRepositoryEx.totalPaidForBooking(bookingId);
        // What was paid, by whom and with which proof is between the desk and the owner.
        List<PaidDtoEx> payments = caller.getRole() == MemberRole.DOCTOR ? List.of() : payments(bookingId);
        return new BillSummaryDtoEx(
            bookingId,
            patientName,
            booking.getState(),
            lines,
            due,
            paid,
            due.subtract(paid),
            false,
            payments,
            proofs.enabled()
        );
    }

    private List<PaidDtoEx> payments(Long bookingId) {
        return paymentRepositoryEx
            .findByBooking_IdOrderByIdAsc(bookingId)
            .stream()
            .filter(p -> p.getAmount().signum() > 0)
            .map(p ->
                new PaidDtoEx(
                    p.getId(),
                    p.getMethod(),
                    p.getAmount(),
                    p.getTransaction() != null ? p.getTransaction().getAt() : null,
                    p.getVerifiedBy() != null ? p.getVerifiedBy().getFullName() : null,
                    p.getProofKey() != null
                )
            )
            .toList();
    }

    private boolean hidesAmounts(Booking booking, ClinicMember caller) {
        return compensation.hidesVisitAmounts(caller, booking.getShiftInstance().getDate());
    }

    /** What every visit in a shift owes and has paid, for the queue (no auth check — callers have already authorized). */
    @Transactional(readOnly = true)
    public Map<Long, VisitTotals> totalsInShift(Long clinicId, Long shiftInstanceId) {
        Map<Long, BigDecimal> paid = paymentRepositoryEx
            .totalsPaidInShift(clinicId, shiftInstanceId)
            .stream()
            .collect(Collectors.toMap(BookingTotal::getBookingId, BookingTotal::getTotal));
        return bookingLineRepositoryEx
            .totalsDueInShift(clinicId, shiftInstanceId)
            .stream()
            .collect(
                Collectors.toMap(BookingTotal::getBookingId, due ->
                    new VisitTotals(due.getTotal(), paid.getOrDefault(due.getBookingId(), BigDecimal.ZERO))
                )
            );
    }

    public record VisitTotals(BigDecimal due, BigDecimal paid) {
        public static final VisitTotals NONE = new VisitTotals(BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /** Total due, for the payment/checkout path (no auth check — callers have already authorized). */
    public BigDecimal totalDue(Long bookingId) {
        return bookingLineRepositoryEx
            .findByBooking_IdOrderByIdAsc(bookingId)
            .stream()
            .map(BillingServiceEx::net)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void requireNothingPaid(Long bookingId) {
        if (paymentRepositoryEx.totalPaidForBooking(bookingId).signum() > 0) {
            throw new BadRequestAlertException(
                "This visit already has a payment — edit the payment instead (a corrected receipt is re-sent)",
                "bookingLine",
                "alreadypaid"
            );
        }
    }

    private BookingLine loadLine(Long clinicId, Long bookingId, Long lineId) {
        return bookingLineRepositoryEx
            .findOneByIdAndBooking_IdAndClinic_Id(lineId, bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Line not found"));
    }

    private Booking load(Long clinicId, Long bookingId) {
        return bookingRepositoryEx
            .findOneByIdAndClinic_Id(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    /** The visit, locked, once it is certain that this member may change its bill now. */
    private Booking loadForChange(Long clinicId, Long bookingId, ClinicMember actor) {
        Booking booking = bookingRepositoryEx
            .findOneForBilling(bookingId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        boolean byDoctor = actor.getRole() == MemberRole.DOCTOR;
        if (byDoctor && !isTreatedBy(booking, actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is another doctor's patient");
        }
        requireOpen(booking);
        if (byDoctor && booking.getState() != BookingState.IN_ROOM && booking.getState() != BookingState.SERVED) {
            throw new BadRequestAlertException("The patient has not been called in yet", "bookingLine", "notcalledin");
        }
        return booking;
    }

    private static boolean isTreatedBy(Booking booking, ClinicMember doctor) {
        ClinicMember treating = booking.getShiftInstance() != null ? booking.getShiftInstance().getDoctorMember() : null;
        return treating != null && treating.getId().equals(doctor.getId());
    }

    private static void requireOpen(Booking booking) {
        if (BookingStateMachineEx.isTerminal(booking.getState())) {
            throw new BadRequestAlertException("Cannot bill a closed visit", "bookingLine", "visitclosed");
        }
    }

    private static void requireValidDiscount(BigDecimal price, BigDecimal discount, String reason) {
        if (discount == null || discount.signum() == 0) {
            return;
        }
        if (reason == null || reason.isBlank()) {
            throw new BadRequestAlertException("A discount needs a reason", "bookingLine", "discountreasonrequired");
        }
        if (discount.compareTo(price) > 0) {
            throw new BadRequestAlertException("The discount is higher than the price", "bookingLine", "discounttoohigh");
        }
    }

    /** The line as the audit log keeps it, since a removed line is gone from the bill. */
    private static String describe(BookingLine l) {
        String text =
            "booking=" +
            l.getBooking().getId() +
            "; service=" +
            l.getServiceItem().getNameAr() +
            "; price=" +
            l.getPriceAtTime().toPlainString() +
            (l.getListPrice() == null ? "" : "; list=" + l.getListPrice().toPlainString() + "; why=" + l.getPriceReason());
        return l.getDiscount() == null || l.getDiscount().signum() == 0
            ? text
            : text + "; discount=" + l.getDiscount().toPlainString() + "; reason=" + l.getDiscountReason();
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
            net(l),
            l.getListPrice(),
            l.getPriceReason()
        );
    }
}

package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.SubstitutionOffer;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.domain.enumeration.SubstitutionResponse;
import com.remotiex.clinicos.repository.ex.BookingLineRepositoryEx;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.LedgerTransactionRepositoryEx;
import com.remotiex.clinicos.repository.ex.ServiceItemRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubstitutionOfferRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.DoctorChoiceDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubstitutionOfferDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.CancelBookingVM;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * FR-43: another doctor takes one shift. The shift's doctor changes, so its visits are settled with whoever treats the
 * patients. Bookings stay confirmed while the desk calls the patients and notes who stays and who cancels.
 */
@Service
@Transactional
public class SubstitutionServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };
    /** Someone was treated already, so the shift can't change hands as a whole. */
    private static final Set<BookingState> STARTED = Set.of(BookingState.IN_ROOM, BookingState.SERVED, BookingState.DONE);

    private final TenantContextEx tenant;
    private final ShiftInstanceRepositoryEx shifts;
    private final ShiftInstanceServiceEx shiftService;
    private final ClinicMemberRepositoryEx members;
    private final BookingRepositoryEx bookings;
    private final BookingLineRepositoryEx lines;
    private final ServiceItemRepositoryEx services;
    private final SubstitutionOfferRepositoryEx offers;
    private final LedgerTransactionRepositoryEx transactions;
    private final CompensationAllocatorEx allocator;
    private final QueueServiceEx queue;
    private final AuditLogRecorderEx audit;

    public SubstitutionServiceEx(
        TenantContextEx tenant,
        ShiftInstanceRepositoryEx shifts,
        ShiftInstanceServiceEx shiftService,
        ClinicMemberRepositoryEx members,
        BookingRepositoryEx bookings,
        BookingLineRepositoryEx lines,
        ServiceItemRepositoryEx services,
        SubstitutionOfferRepositoryEx offers,
        LedgerTransactionRepositoryEx transactions,
        CompensationAllocatorEx allocator,
        QueueServiceEx queue,
        AuditLogRecorderEx audit
    ) {
        this.tenant = tenant;
        this.shifts = shifts;
        this.shiftService = shiftService;
        this.members = members;
        this.bookings = bookings;
        this.lines = lines;
        this.services = services;
        this.offers = offers;
        this.transactions = transactions;
        this.allocator = allocator;
        this.queue = queue;
        this.audit = audit;
    }

    /** Gives the shift to another doctor, or back to the planned one, which needs no calls: patients booked with them. */
    @Transactional(isolation = Isolation.READ_COMMITTED) // Reads after the lock must see what was just booked.
    public ShiftInstanceDtoEx changeDoctor(Long clinicId, Long shiftId, Long doctorMemberId) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        load(clinicId, shiftId);
        ShiftInstance shift = shifts.lock(shiftId);
        ClinicMember current = shift.getDoctorMember();
        if (current.getId().equals(doctorMemberId)) {
            return shiftService.getInstance(clinicId, shiftId);
        }
        ClinicMember next = members
            .findOneByIdAndClinic_Id(doctorMemberId, clinicId)
            .filter(m -> m.getRole() == MemberRole.DOCTOR && m.getStatus() == MemberStatus.ACTIVE)
            .orElseThrow(() -> refused("Not an active doctor of this clinic", "invaliddoctor"));
        requireNotStarted(shift);
        requireFree(next, shift);
        allocator.effectiveOn(clinicId, doctorMemberId, shift.getDate()); // refuses a doctor whose pay isn't set

        ClinicMember planned = shift.getReplacedDoctor() != null ? shift.getReplacedDoctor() : current;
        boolean backToPlanned = planned.getId().equals(doctorMemberId);
        shift.setDoctorMember(next);
        shift.setReplacedDoctor(backToPlanned ? null : planned);
        shifts.save(shift);

        offers.deleteAll(offers.findByShiftInstance_IdOrderByIdAsc(shiftId));
        for (Booking booking : bookings.findByShiftInstance_IdAndStateInOrderByQueueNumberAsc(shiftId, Set.of(BookingState.CONFIRMED))) {
            if (backToPlanned) {
                reprice(booking, next);
            } else {
                offers.save(
                    new SubstitutionOffer()
                        .clinic(shift.getClinic())
                        .shiftInstance(shift)
                        .booking(booking)
                        .substituteMember(next)
                        .priceDelta(priceDelta(booking, next))
                        .response(SubstitutionResponse.PENDING)
                );
            }
        }
        audit.record(
            shift.getClinic(),
            actor.getUserProfile(),
            "ShiftInstance",
            shiftId,
            "SUBSTITUTE",
            "doctor=" + name(current),
            "date=" + shift.getDate() + "; doctor=" + name(next)
        );
        return shiftService.getInstance(clinicId, shiftId);
    }

    /** The clinic's other active doctors. Whether one is free is checked when they are chosen. */
    @Transactional(readOnly = true)
    public List<DoctorChoiceDtoEx> doctors(Long clinicId, Long shiftId) {
        tenant.requireMember(clinicId, DESK);
        Long current = load(clinicId, shiftId).getDoctorMember().getId();
        return members
            .findByClinic_IdAndRoleInOrderByIdAsc(clinicId, List.of(MemberRole.DOCTOR))
            .stream()
            .filter(m -> m.getStatus() == MemberStatus.ACTIVE && !m.getId().equals(current))
            .map(m -> new DoctorChoiceDtoEx(m.getId(), name(m)))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<SubstitutionOfferDtoEx> offers(Long clinicId, Long shiftId) {
        tenant.requireMember(clinicId, DESK);
        load(clinicId, shiftId);
        return offers
            .findByShiftInstance_IdOrderByIdAsc(shiftId)
            .stream()
            // One that was answered stays on the list. One that was cancelled or arrived meanwhile needs no call.
            .filter(o -> o.getResponse() != SubstitutionResponse.PENDING || o.getBooking().getState() == BookingState.CONFIRMED)
            .map(o -> {
                Booking b = o.getBooking();
                return new SubstitutionOfferDtoEx(
                    o.getId(),
                    b.getId(),
                    b.getProfile().getFullName(),
                    b.getAccount().getPhone(),
                    b.getQueueNumber(),
                    o.getPriceDelta(),
                    o.getResponse()
                );
            })
            .toList();
    }

    /** What the patient said on the phone. */
    public List<SubstitutionOfferDtoEx> answer(Long clinicId, Long shiftId, Long offerId, boolean stays) {
        tenant.requireMember(clinicId, DESK);
        SubstitutionOffer offer = offers
            .findOneByIdAndShiftInstance_IdAndClinic_Id(offerId, shiftId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offer not found"));
        if (offer.getResponse() != SubstitutionResponse.PENDING || offer.getBooking().getState() != BookingState.CONFIRMED) {
            throw refused("This patient has already answered or arrived", "alreadyanswered");
        }
        if (stays) {
            reprice(offer.getBooking(), offer.getSubstituteMember());
        } else {
            CancelBookingVM cancel = new CancelBookingVM();
            cancel.setReason("substitute doctor");
            queue.cancel(clinicId, offer.getBooking().getId(), cancel);
        }
        offer.setResponse(stays ? SubstitutionResponse.STAY : SubstitutionResponse.CANCEL);
        offer.setRespondedAt(Instant.now());
        offers.save(offer);
        return offers(clinicId, shiftId);
    }

    // --- Prices ---

    private BigDecimal priceDelta(Booking booking, ClinicMember doctor) {
        return visitLine(booking)
            .flatMap(line -> sameService(booking, doctor).map(s -> price(s, booking).subtract(line.getPriceAtTime())))
            .orElse(BigDecimal.ZERO);
    }

    /** Bills the visit as this doctor's own service, if the price list has the visit's service per doctor. */
    private void reprice(Booking booking, ClinicMember doctor) {
        Optional<BookingLine> line = visitLine(booking);
        sameService(booking, doctor).ifPresent(service -> {
            booking.setVisitTypeService(service);
            bookings.save(booking);
            line.ifPresent(l -> {
                BigDecimal price = price(service, booking);
                l.setServiceItem(service);
                l.setPriceAtTime(price);
                l.setListPrice(null);
                l.setPriceReason(null);
                if (l.getDiscount() != null) {
                    l.setDiscount(l.getDiscount().min(price));
                }
                lines.save(l);
            });
        });
    }

    private static BigDecimal price(ServiceItem service, Booking booking) {
        return BookingServiceEx.priceFor(service, booking.getParentBooking(), booking.getShiftInstance());
    }

    /** The line that was billed when the visit was booked. */
    private Optional<BookingLine> visitLine(Booking booking) {
        ServiceItem visitType = booking.getVisitTypeService();
        return visitType == null
            ? Optional.empty()
            : lines
                  .findByBooking_IdOrderByIdAsc(booking.getId())
                  .stream()
                  .filter(l -> l.getServiceItem().getId().equals(visitType.getId()))
                  .findFirst();
    }

    /** This doctor's version of a service that belongs to another doctor. Empty for a service of the whole clinic. */
    private Optional<ServiceItem> sameService(Booking booking, ClinicMember doctor) {
        ServiceItem booked = booking.getVisitTypeService();
        if (booked == null || booked.getDoctorMember() == null || booked.getDoctorMember().getId().equals(doctor.getId())) {
            return Optional.empty();
        }
        List<ServiceItem> sameKind = services
            .findByClinic_IdOrderByIdAsc(booking.getClinic().getId())
            .stream()
            .filter(s -> Boolean.TRUE.equals(s.getActive()) && s.getKind() == booked.getKind())
            .filter(s -> s.getDoctorMember() == null || s.getDoctorMember().getId().equals(doctor.getId()))
            .toList();
        return sameKind
            .stream()
            .filter(s -> s.getNameAr().equals(booked.getNameAr()))
            .findFirst()
            .or(() -> sameKind.size() == 1 ? Optional.of(sameKind.getFirst()) : Optional.empty());
    }

    // --- Checks ---

    private void requireNotStarted(ShiftInstance shift) {
        if (shift.getStatus() == ShiftStatus.CANCELLED || shift.getStatus() == ShiftStatus.CLOSED) {
            throw refused("Shift is " + shift.getStatus(), "shiftnotopen");
        }
        if (bookings.existsByShiftInstance_IdAndStateIn(shift.getId(), STARTED) || transactions.existsByShiftInstance_Id(shift.getId())) {
            throw refused("Patients were already seen or paid in this shift", "shiftstarted");
        }
    }

    private void requireFree(ClinicMember doctor, ShiftInstance shift) {
        boolean busy = shifts
            .findByClinic_IdAndDateBetweenOrderByDateAscStartTimeAsc(shift.getClinic().getId(), shift.getDate(), shift.getDate())
            .stream()
            .filter(s -> !s.getId().equals(shift.getId()) && s.getStatus() != ShiftStatus.CANCELLED)
            .filter(s -> s.getDoctorMember().getId().equals(doctor.getId()))
            .anyMatch(s -> s.getStartTime().compareTo(shift.getEndTime()) < 0 && shift.getStartTime().compareTo(s.getEndTime()) < 0);
        if (busy) {
            throw refused("This doctor has another shift at the same time", "doctorbusy");
        }
    }

    private ShiftInstance load(Long clinicId, Long shiftId) {
        return shifts
            .findOneByIdAndClinic_Id(shiftId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"));
    }

    private static String name(ClinicMember doctor) {
        return doctor.getUserProfile().getFullName();
    }

    private static BadRequestAlertException refused(String message, String key) {
        return new BadRequestAlertException(message, "substitution", key);
    }
}

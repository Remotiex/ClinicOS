package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftInstanceRepositoryEx;
import com.remotiex.clinicos.repository.ex.ShiftTemplateRepositoryEx;
import com.remotiex.clinicos.repository.ex.WaitlistRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.dto.SlotDtoEx;
import com.remotiex.clinicos.service.ex.mapper.OpsMapperEx;
import com.remotiex.clinicos.service.ex.util.BookingStateMachineEx;
import com.remotiex.clinicos.service.ex.util.SlotUtilEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Turns recurring weekly {@link ShiftTemplate}s into dated {@link ShiftInstance}s. Bookings attach to
 * INSTANCES (which carry capacity + the queue counter), never to templates.
 *
 * <p>Materialization is <b>on demand</b> (when a day/week is first viewed or booked) and idempotent:
 * the {@code unique(template_id, date)} index guarantees at most one instance per template per date.
 * If two requests race, one hits the constraint — the caller retries and finds the committed row.
 */
@Service
@Transactional
public class ShiftInstanceServiceEx {

    private final TenantContextEx tenant;
    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ShiftTemplateRepositoryEx shiftTemplateRepositoryEx;
    private final ShiftInstanceRepositoryEx shiftInstanceRepositoryEx;
    private final BookingRepositoryEx bookingRepositoryEx;
    private final WaitlistRepositoryEx waitlist;

    public ShiftInstanceServiceEx(
        TenantContextEx tenant,
        ClinicRepositoryEx clinicRepositoryEx,
        ShiftTemplateRepositoryEx shiftTemplateRepositoryEx,
        ShiftInstanceRepositoryEx shiftInstanceRepositoryEx,
        BookingRepositoryEx bookingRepositoryEx,
        WaitlistRepositoryEx waitlist
    ) {
        this.waitlist = waitlist;
        this.tenant = tenant;
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.shiftTemplateRepositoryEx = shiftTemplateRepositoryEx;
        this.shiftInstanceRepositoryEx = shiftInstanceRepositoryEx;
        this.bookingRepositoryEx = bookingRepositoryEx;
    }

    /** LocalDate → the weekday convention used by ShiftTemplate: 0=Sunday … 6=Saturday. */
    static int weekdayOf(LocalDate date) {
        return date.getDayOfWeek().getValue() % 7; // Mon=1..Sun=7 → Sun=0..Sat=6
    }

    /** Materialize (if needed) and return every shift in [from, to]. Drives the day + week calendars. */
    public List<ShiftInstanceDtoEx> listRange(Long clinicId, LocalDate from, LocalDate to) {
        tenant.requireMember(clinicId);
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'to' must not be before 'from'");
        }
        Clinic clinic = clinicRepositoryEx
            .findById(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        List<ShiftTemplate> templates = shiftTemplateRepositoryEx.findByClinic_IdOrderByWeekdayAscStartTimeAsc(clinicId);
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            int weekday = weekdayOf(date);
            for (ShiftTemplate template : templates) {
                if (Boolean.TRUE.equals(template.getActive()) && template.getWeekday() != null && template.getWeekday() == weekday) {
                    materialize(clinic, template, date);
                }
            }
        }

        List<ShiftInstance> instances = shiftInstanceRepositoryEx.findByClinic_IdAndDateBetweenOrderByDateAscStartTimeAsc(
            clinicId,
            from,
            to
        );
        return toDtos(instances);
    }

    /** Maps shifts with their occupied-seat counts fetched in ONE grouped query (no N+1 over a week). */
    private List<ShiftInstanceDtoEx> toDtos(List<ShiftInstance> instances) {
        if (instances.isEmpty()) {
            return List.of();
        }
        List<Long> ids = instances.stream().map(ShiftInstance::getId).toList();
        Map<Long, Long> seats = occupiedSeatCounts(ids);
        Map<Long, Long> waiting = waitingCounts(ids);
        List<ShiftInstanceDtoEx> dtos = new ArrayList<>(instances.size());
        for (ShiftInstance si : instances) {
            dtos.add(
                OpsMapperEx.from(
                    si,
                    BookingServiceEx.bookingModeOf(si),
                    seats.getOrDefault(si.getId(), 0L),
                    waiting.getOrDefault(si.getId(), 0L)
                )
            );
        }
        return dtos;
    }

    /**
     * Seats taken, counted the SAME way the booking endpoint enforces capacity — so what the calendar
     * shows as "3 remaining" is exactly what the server will still accept. Cancellations and no-shows
     * give their seat back here (FR-24/FR-42); DONE visits do not.
     */
    private Map<Long, Long> occupiedSeatCounts(List<Long> shiftInstanceIds) {
        return bookingRepositoryEx
            .countLiveByShiftInstanceIds(shiftInstanceIds, BookingStateMachineEx.seatConsumingStates())
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ShiftBookingCount::getShiftInstanceId, BookingRepositoryEx.ShiftBookingCount::getTotal)
            );
    }

    private Map<Long, Long> waitingCounts(List<Long> shiftInstanceIds) {
        return waitlist
            .countByShift(shiftInstanceIds, WaitlistStatus.WAITING)
            .stream()
            .collect(
                Collectors.toMap(BookingRepositoryEx.ShiftBookingCount::getShiftInstanceId, BookingRepositoryEx.ShiftBookingCount::getTotal)
            );
    }

    /**
     * FR-03: the bookable appointment times of a SLOTS shift, and who holds each one.
     *
     * <p>Slots are derived from the shift itself — {@code window ÷ capacity} — so "11:00–14:00, cap 20"
     * means twenty 9-minute appointments. A cancelled booking releases its slot, so a freed time shows
     * as {@code taken: false} again and can be re-offered.
     */
    @Transactional(readOnly = true)
    public List<SlotDtoEx> slots(Long clinicId, Long shiftInstanceId) {
        tenant.requireMember(clinicId);
        ShiftInstance shift = shiftInstanceRepositoryEx
            .findOneByIdAndClinic_Id(shiftInstanceId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"));

        if (BookingServiceEx.bookingModeOf(shift) != BookingMode.SLOTS) {
            throw new BadRequestAlertException(
                "This shift is number-based (نمرة), not time-slotted — it has no slots",
                "shift",
                "notslotted"
            );
        }

        // Slot index == queueNumber. Cancelled bookings have released theirs (queueNumber = null).
        // A DONE visit still HOLDS its slot — that 11:30 was used up, so it must not read as bookable.
        Map<Integer, Booking> holders = new HashMap<>();
        for (Booking b : bookingRepositoryEx.findByShiftInstance_IdAndQueueNumberIsNotNullAndStateIn(
            shiftInstanceId,
            BookingStateMachineEx.seatConsumingStates()
        )) {
            holders.put(b.getQueueNumber(), b);
        }

        return SlotUtilEx.slotsOf(shift.getStartTime(), shift.getEndTime(), shift.getCapacity())
            .stream()
            .map(slot -> {
                Booking holder = holders.get(slot.index());
                return new SlotDtoEx(
                    slot.index(),
                    slot.startTime(),
                    slot.endTime(),
                    holder != null,
                    holder != null ? holder.getId() : null,
                    holder != null && holder.getProfile() != null ? holder.getProfile().getFullName() : null
                );
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public ShiftInstanceDtoEx getInstance(Long clinicId, Long shiftInstanceId) {
        tenant.requireMember(clinicId);
        ShiftInstance si = shiftInstanceRepositoryEx
            .findOneByIdAndClinic_Id(shiftInstanceId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift instance not found"));
        long seats = occupiedSeatCounts(List.of(si.getId())).getOrDefault(si.getId(), 0L);
        return OpsMapperEx.from(
            si,
            BookingServiceEx.bookingModeOf(si),
            seats,
            waitingCounts(List.of(si.getId())).getOrDefault(si.getId(), 0L)
        );
    }

    /** Find-or-create the instance for (template, date). Capacity + times are copied from the template. */
    private ShiftInstance materialize(Clinic clinic, ShiftTemplate template, LocalDate date) {
        return shiftInstanceRepositoryEx.findOneByTemplate_IdAndDate(template.getId(), date).orElseGet(() -> {
            ShiftInstance created = new ShiftInstance()
                .clinic(clinic)
                .template(template)
                .doctorMember(template.getDoctorMember())
                .date(date)
                .startTime(template.getStartTime())
                .endTime(template.getEndTime())
                .capacity(template.getCapacity())
                .status(ShiftStatus.SCHEDULED)
                .nextQueueNumber(1);
            shiftInstanceRepositoryEx.save(created);
            return created;
        });
    }
}

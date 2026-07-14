package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicClockEx;
import com.remotiex.clinicos.service.ex.QueueServiceEx;
import com.remotiex.clinicos.service.ex.ShiftInstanceServiceEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.dto.SlotDtoEx;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dated shifts (the day + week calendars) and the live queue for one shift.
 *
 * <p>Listing a range MATERIALIZES the shifts for those dates on demand.
 */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/shift-instances")
public class ShiftInstanceResourceEx {

    private final ShiftInstanceServiceEx shiftInstanceService;
    private final QueueServiceEx queueService;
    private final ClinicClockEx clock;

    public ShiftInstanceResourceEx(ShiftInstanceServiceEx shiftInstanceService, QueueServiceEx queueService, ClinicClockEx clock) {
        this.shiftInstanceService = shiftInstanceService;
        this.queueService = queueService;
        this.clock = clock;
    }

    /**
     * Pass {@code date} for a single day, or {@code from}+{@code to} for a week.
     *
     * <p>If two clients materialize the same day at the exact same moment, one loses the
     * {@code unique(template_id, date)} race — we simply retry, and the second attempt (a fresh
     * transaction) sees the row the winner committed.
     */
    @GetMapping
    public List<ShiftInstanceDtoEx> list(
        @PathVariable Long clinicId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        // "today" means the CLINIC's today (Africa/Cairo), not the server's.
        LocalDate start = date != null ? date : (from != null ? from : clock.today());
        LocalDate end = date != null ? date : (to != null ? to : start);
        try {
            return shiftInstanceService.listRange(clinicId, start, end);
        } catch (DataIntegrityViolationException raced) {
            return shiftInstanceService.listRange(clinicId, start, end);
        }
    }

    @GetMapping("/{shiftInstanceId}")
    public ShiftInstanceDtoEx get(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return shiftInstanceService.getInstance(clinicId, shiftInstanceId);
    }

    /**
     * FR-03: the appointment slots of a time-slotted shift, and which are free.
     *
     * <p>Only valid when the shift's {@code bookingMode} is {@code SLOTS} — a number-based shift has no
     * slots and returns {@code 400 notslotted}.
     */
    @GetMapping("/{shiftInstanceId}/slots")
    public List<SlotDtoEx> slots(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return shiftInstanceService.slots(clinicId, shiftInstanceId);
    }

    /** The live queue screen: everyone in this shift, in serving order. */
    @GetMapping("/{shiftInstanceId}/queue")
    public List<BookingDtoEx> queue(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return queueService.getQueue(clinicId, shiftInstanceId);
    }
}

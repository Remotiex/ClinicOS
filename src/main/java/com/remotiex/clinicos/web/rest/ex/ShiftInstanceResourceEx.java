package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicClockEx;
import com.remotiex.clinicos.service.ex.QueueServiceEx;
import com.remotiex.clinicos.service.ex.ShiftInstanceServiceEx;
import com.remotiex.clinicos.service.ex.SubstitutionServiceEx;
import com.remotiex.clinicos.service.ex.WaitlistServiceEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.service.ex.dto.DoctorChoiceDtoEx;
import com.remotiex.clinicos.service.ex.dto.ShiftInstanceDtoEx;
import com.remotiex.clinicos.service.ex.dto.SlotDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubstitutionOfferDtoEx;
import com.remotiex.clinicos.service.ex.dto.WaitlistEntryDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.JoinWaitlistVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubstituteVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubstitutionAnswerVM;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final SubstitutionServiceEx substitutions;
    private final WaitlistServiceEx waitlist;

    public ShiftInstanceResourceEx(
        ShiftInstanceServiceEx shiftInstanceService,
        QueueServiceEx queueService,
        ClinicClockEx clock,
        SubstitutionServiceEx substitutions,
        WaitlistServiceEx waitlist
    ) {
        this.substitutions = substitutions;
        this.waitlist = waitlist;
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

    /** FR-43: another doctor takes this shift, or the planned one takes it back. */
    @PutMapping("/{shiftInstanceId}/doctor")
    public ShiftInstanceDtoEx changeDoctor(
        @PathVariable Long clinicId,
        @PathVariable Long shiftInstanceId,
        @Valid @RequestBody SubstituteVM vm
    ) {
        return substitutions.changeDoctor(clinicId, shiftInstanceId, vm.doctorMemberId());
    }

    /** Who can take this shift instead. */
    @GetMapping("/{shiftInstanceId}/doctors")
    public List<DoctorChoiceDtoEx> doctors(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return substitutions.doctors(clinicId, shiftInstanceId);
    }

    /** The patients to call about the substitute, and what they answered. */
    @GetMapping("/{shiftInstanceId}/substitution-offers")
    public List<SubstitutionOfferDtoEx> offers(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return substitutions.offers(clinicId, shiftInstanceId);
    }

    @PostMapping("/{shiftInstanceId}/substitution-offers/{offerId}/answer")
    public List<SubstitutionOfferDtoEx> answer(
        @PathVariable Long clinicId,
        @PathVariable Long shiftInstanceId,
        @PathVariable Long offerId,
        @RequestBody SubstitutionAnswerVM vm
    ) {
        return substitutions.answer(clinicId, shiftInstanceId, offerId, vm.stays());
    }

    /** FR-42: who is waiting for a seat, first come first. */
    @GetMapping("/{shiftInstanceId}/waitlist")
    public List<WaitlistEntryDtoEx> waitlist(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return waitlist.list(clinicId, shiftInstanceId);
    }

    @PostMapping("/{shiftInstanceId}/waitlist")
    public List<WaitlistEntryDtoEx> joinWaitlist(
        @PathVariable Long clinicId,
        @PathVariable Long shiftInstanceId,
        @Valid @RequestBody JoinWaitlistVM vm
    ) {
        return waitlist.join(clinicId, shiftInstanceId, vm.profileId());
    }

    @DeleteMapping("/{shiftInstanceId}/waitlist/{entryId}")
    public List<WaitlistEntryDtoEx> leaveWaitlist(
        @PathVariable Long clinicId,
        @PathVariable Long shiftInstanceId,
        @PathVariable Long entryId
    ) {
        return waitlist.leave(clinicId, shiftInstanceId, entryId);
    }

    /** The live queue screen: everyone in this shift, in serving order. */
    @GetMapping("/{shiftInstanceId}/queue")
    public List<BookingDtoEx> queue(@PathVariable Long clinicId, @PathVariable Long shiftInstanceId) {
        return queueService.getQueue(clinicId, shiftInstanceId);
    }
}

package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.DayCloseServiceEx;
import com.remotiex.clinicos.service.ex.dto.DayCloseDtoEx;
import com.remotiex.clinicos.service.ex.dto.DayClosePreviewDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.DayCloseVM;
import com.remotiex.clinicos.web.rest.ex.vm.NoShowsVM;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** FR-20 end-of-day: accrues shift rent, reconciles the drawer, closes the day's shifts. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/day-close")
public class DayCloseResourceEx {

    private final DayCloseServiceEx dayClose;

    public DayCloseResourceEx(DayCloseServiceEx dayClose) {
        this.dayClose = dayClose;
    }

    @GetMapping
    public DayCloseDtoEx get(@PathVariable Long clinicId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return dayClose.get(clinicId, date).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Day not closed yet"));
    }

    /**
     * S-07: what closing WOULD produce, without closing. Safe to call repeatedly; the FE shows
     * discrepancy = countedCash - expectedCash live, before the receptionist confirms.
     */
    @GetMapping("/preview")
    public DayClosePreviewDtoEx preview(
        @PathVariable Long clinicId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return dayClose.preview(clinicId, date);
    }

    /** The visits nobody came for. Answers with the preview as it is now. */
    @PostMapping("/no-shows")
    public DayClosePreviewDtoEx noShows(@PathVariable Long clinicId, @Valid @RequestBody NoShowsVM vm) {
        return dayClose.markNoShows(clinicId, vm);
    }

    @PostMapping
    public ResponseEntity<DayCloseDtoEx> close(@PathVariable Long clinicId, @Valid @RequestBody DayCloseVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dayClose.close(clinicId, vm));
    }
}

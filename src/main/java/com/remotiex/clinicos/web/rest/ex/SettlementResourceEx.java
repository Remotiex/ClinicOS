package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.SettlementServiceEx;
import com.remotiex.clinicos.service.ex.dto.SettlementDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.PayoutVM;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

/**
 * Doctor↔owner settlement. Owner may read any doctor's; a doctor may read only his own.
 * The response carries the full dispute pack (every contributing ledger entry).
 */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/doctors/{memberId}/settlement")
public class SettlementResourceEx {

    private final SettlementServiceEx settlements;

    public SettlementResourceEx(SettlementServiceEx settlements) {
        this.settlements = settlements;
    }

    @GetMapping
    public SettlementDtoEx report(
        @PathVariable Long clinicId,
        @PathVariable Long memberId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return settlements.report(clinicId, memberId, from, to);
    }

    /** Owner pays the doctor out. */
    @PostMapping("/payout")
    public SettlementDtoEx payout(@PathVariable Long clinicId, @PathVariable Long memberId, @Valid @RequestBody PayoutVM vm) {
        return settlements.payout(clinicId, memberId, vm);
    }
}

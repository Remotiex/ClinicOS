package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import com.remotiex.clinicos.service.ex.ComplaintServiceEx;
import com.remotiex.clinicos.service.ex.dto.ComplaintDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ResolveComplaintVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** FR-58: OWNER ONLY. The receptionist being audited must never see these. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/complaints")
public class ComplaintResourceEx {

    private final ComplaintServiceEx complaints;

    public ComplaintResourceEx(ComplaintServiceEx complaints) {
        this.complaints = complaints;
    }

    @GetMapping
    public List<ComplaintDtoEx> list(@PathVariable Long clinicId, @RequestParam(required = false) ComplaintStatus status) {
        return complaints.list(clinicId, status);
    }

    /** ADJUST ⇒ reversal + corrected receipt (OWNER_OVERRIDE, reason mandatory). DISMISS ⇒ closed. */
    @PostMapping("/{complaintId}/resolve")
    public ComplaintDtoEx resolve(@PathVariable Long clinicId, @PathVariable Long complaintId, @Valid @RequestBody ResolveComplaintVM vm) {
        return complaints.resolve(clinicId, complaintId, vm);
    }
}

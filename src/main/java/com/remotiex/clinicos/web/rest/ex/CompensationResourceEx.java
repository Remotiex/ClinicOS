package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.CompensationServiceEx;
import com.remotiex.clinicos.service.ex.dto.CompensationDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.CompensationVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Doctor compensation agreements (owner only). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/doctors/{memberId}/compensation")
public class CompensationResourceEx {

    private final CompensationServiceEx compensationService;

    public CompensationResourceEx(CompensationServiceEx compensationService) {
        this.compensationService = compensationService;
    }

    @PostMapping
    public ResponseEntity<CompensationDtoEx> create(
        @PathVariable Long clinicId,
        @PathVariable Long memberId,
        @Valid @RequestBody CompensationVM vm
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compensationService.create(clinicId, memberId, vm));
    }

    @GetMapping
    public List<CompensationDtoEx> list(@PathVariable Long clinicId, @PathVariable Long memberId) {
        return compensationService.list(clinicId, memberId);
    }
}

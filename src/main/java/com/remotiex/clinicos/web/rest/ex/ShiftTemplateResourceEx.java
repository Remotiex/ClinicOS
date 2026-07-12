package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ShiftTemplateServiceEx;
import com.remotiex.clinicos.service.ex.dto.ShiftTemplateDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ShiftTemplateVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Weekly shift templates per doctor. Owner writes; any active member reads. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/shifts")
public class ShiftTemplateResourceEx {

    private final ShiftTemplateServiceEx shiftTemplateService;

    public ShiftTemplateResourceEx(ShiftTemplateServiceEx shiftTemplateService) {
        this.shiftTemplateService = shiftTemplateService;
    }

    @PostMapping
    public ResponseEntity<ShiftTemplateDtoEx> create(@PathVariable Long clinicId, @Valid @RequestBody ShiftTemplateVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shiftTemplateService.create(clinicId, vm));
    }

    @GetMapping
    public List<ShiftTemplateDtoEx> list(@PathVariable Long clinicId, @RequestParam(required = false) Long doctorMemberId) {
        return shiftTemplateService.list(clinicId, doctorMemberId);
    }

    @PutMapping("/{shiftId}")
    public ShiftTemplateDtoEx update(@PathVariable Long clinicId, @PathVariable Long shiftId, @Valid @RequestBody ShiftTemplateVM vm) {
        return shiftTemplateService.update(clinicId, shiftId, vm);
    }
}

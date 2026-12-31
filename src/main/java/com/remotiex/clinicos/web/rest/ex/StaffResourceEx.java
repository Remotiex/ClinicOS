package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.StaffServiceEx;
import com.remotiex.clinicos.service.ex.dto.StaffDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddStaffVM;
import com.remotiex.clinicos.web.rest.ex.vm.StaffStatusVM;
import com.remotiex.clinicos.web.rest.ex.vm.TreatsPatientsVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Owner-managed clinic staff. Authorization enforced in the service (OWNER of {clinicId}). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/staff")
public class StaffResourceEx {

    private final StaffServiceEx staffService;

    public StaffResourceEx(StaffServiceEx staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    public ResponseEntity<StaffDtoEx> addStaff(@PathVariable Long clinicId, @Valid @RequestBody AddStaffVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffService.addStaff(clinicId, vm));
    }

    @GetMapping
    public List<StaffDtoEx> listStaff(@PathVariable Long clinicId) {
        return staffService.listStaff(clinicId);
    }

    /** The owner's own row: whether they are also a doctor here. */
    @PutMapping("/me/treats-patients")
    public StaffDtoEx setTreatsPatients(@PathVariable Long clinicId, @Valid @RequestBody TreatsPatientsVM vm) {
        return staffService.setTreatsPatients(clinicId, vm.treatsPatients());
    }

    @PatchMapping("/{memberId}/status")
    public StaffDtoEx setStatus(@PathVariable Long clinicId, @PathVariable Long memberId, @Valid @RequestBody StaffStatusVM vm) {
        return staffService.setStatus(clinicId, memberId, vm);
    }
}

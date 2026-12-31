package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PatientServiceEx;
import com.remotiex.clinicos.service.ex.dto.PatientAccountRowDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.BlockPatientVM;
import com.remotiex.clinicos.web.rest.ex.vm.CreatePatientVM;
import com.remotiex.clinicos.web.rest.ex.vm.UpdatePatientProfileVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Patients (accounts = phones, profiles = the people on them). Clinic-scoped. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/patients")
public class PatientResourceEx {

    private final PatientServiceEx patientService;

    public PatientResourceEx(PatientServiceEx patientService) {
        this.patientService = patientService;
    }

    /** Desk step 1. {@code 404} = no such patient in this clinic ⇒ show quick-create. */
    @GetMapping
    public ResponseEntity<PatientDtoEx> lookup(@PathVariable Long clinicId, @RequestParam String phone) {
        return patientService
            .lookupByPhone(clinicId, phone)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Quick-create a profile; the account (phone) is found-or-created. Returns the whole family. */
    @PostMapping
    public ResponseEntity<PatientDtoEx> createProfile(@PathVariable Long clinicId, @Valid @RequestBody CreatePatientVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.createProfile(clinicId, vm));
    }

    /**
     * S-05 search: matches an account's phone OR any profile on it by name. A hit returns the WHOLE
     * family (accounts with their profiles nested underneath), not just the profile that matched.
     */
    @GetMapping("/search")
    public List<PatientAccountRowDtoEx> search(
        @PathVariable Long clinicId,
        @RequestParam String q,
        @RequestParam(required = false) Integer limit
    ) {
        return patientService.search(clinicId, q, limit);
    }

    /**
     * S-05 "browse all" — every account (family) in the clinic, paginated, no query typed yet. Same
     * account/profile shape as {@code /search} so the FE can reuse one list component for both.
     */
    @GetMapping("/list")
    public Page<PatientAccountRowDtoEx> list(
        @PathVariable Long clinicId,
        @ParameterObject @PageableDefault(sort = "phone") Pageable pageable
    ) {
        return patientService.list(clinicId, pageable);
    }

    /** The patient record (FR-40): identity + visit history + no-show counts, per PROFILE. */
    @GetMapping("/profiles/{profileId}")
    public PatientRecordDtoEx getRecord(@PathVariable Long clinicId, @PathVariable Long profileId) {
        return patientService.getRecord(clinicId, profileId);
    }

    /** Edit a profile's own fields. Does not move it to a different account/phone. */
    @PutMapping("/profiles/{profileId}")
    public PatientRecordDtoEx updateProfile(
        @PathVariable Long clinicId,
        @PathVariable Long profileId,
        @Valid @RequestBody UpdatePatientProfileVM vm
    ) {
        return patientService.updateProfile(clinicId, profileId, vm);
    }

    /** FR-39: block a phone number from booking in this clinic. Applies to everyone on it. */
    @PutMapping("/accounts/{accountId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void block(@PathVariable Long clinicId, @PathVariable Long accountId, @Valid @RequestBody BlockPatientVM vm) {
        patientService.block(clinicId, accountId, vm.getReason());
    }

    @DeleteMapping("/accounts/{accountId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(@PathVariable Long clinicId, @PathVariable Long accountId) {
        patientService.unblock(clinicId, accountId);
    }
}

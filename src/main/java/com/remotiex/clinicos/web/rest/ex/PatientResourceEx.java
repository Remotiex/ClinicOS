package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PatientServiceEx;
import com.remotiex.clinicos.service.ex.dto.PatientDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientRecordDtoEx;
import com.remotiex.clinicos.service.ex.dto.PatientSearchRowDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.CreatePatientVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
     * S-05 search by NAME or phone. Each row carries the no-show badge counts, so the results list
     * renders in one call.
     */
    @GetMapping("/search")
    public List<PatientSearchRowDtoEx> search(
        @PathVariable Long clinicId,
        @RequestParam String q,
        @RequestParam(required = false) Integer limit
    ) {
        return patientService.search(clinicId, q, limit);
    }

    /**
     * S-05 "browse all" — every patient in the clinic, paginated, no query typed yet. Same row shape
     * as {@code /search} so the FE can reuse one list-row component for both.
     */
    @GetMapping("/list")
    public Page<PatientSearchRowDtoEx> list(
        @PathVariable Long clinicId,
        @ParameterObject @PageableDefault(sort = "fullName") Pageable pageable
    ) {
        return patientService.list(clinicId, pageable);
    }

    /** The patient record (FR-40): identity + visit history + no-show counts, per PROFILE. */
    @GetMapping("/profiles/{profileId}")
    public PatientRecordDtoEx getRecord(@PathVariable Long clinicId, @PathVariable Long profileId) {
        return patientService.getRecord(clinicId, profileId);
    }
}

package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.OwnerSubscriptionServiceEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ChoosePlanVM;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** What the clinic pays ClinicOS. Authorization enforced in the service (OWNER of {clinicId}). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/subscription")
public class SubscriptionResourceEx {

    private final OwnerSubscriptionServiceEx service;

    public SubscriptionResourceEx(OwnerSubscriptionServiceEx service) {
        this.service = service;
    }

    @GetMapping
    public SubscriptionDtoEx get(@PathVariable Long clinicId) {
        return service.get(clinicId);
    }

    @PutMapping("/plan")
    public SubscriptionDtoEx choosePlan(@PathVariable Long clinicId, @Valid @RequestBody ChoosePlanVM vm) {
        return service.choosePlan(clinicId, vm.planId());
    }
}

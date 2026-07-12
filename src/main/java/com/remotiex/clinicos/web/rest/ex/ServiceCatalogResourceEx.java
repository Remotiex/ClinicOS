package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ServiceCatalogServiceEx;
import com.remotiex.clinicos.service.ex.dto.ServiceItemDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ServiceItemVM;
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

/** Clinic price list. Owner writes; any active member can read (needed for booking/checkout). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/services")
public class ServiceCatalogResourceEx {

    private final ServiceCatalogServiceEx serviceCatalog;

    public ServiceCatalogResourceEx(ServiceCatalogServiceEx serviceCatalog) {
        this.serviceCatalog = serviceCatalog;
    }

    @PostMapping
    public ResponseEntity<ServiceItemDtoEx> create(@PathVariable Long clinicId, @Valid @RequestBody ServiceItemVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceCatalog.create(clinicId, vm));
    }

    @GetMapping
    public List<ServiceItemDtoEx> list(@PathVariable Long clinicId, @RequestParam(required = false) Long doctorMemberId) {
        return serviceCatalog.list(clinicId, doctorMemberId);
    }

    @PutMapping("/{serviceId}")
    public ServiceItemDtoEx update(
        @PathVariable Long clinicId,
        @PathVariable Long serviceId,
        @Valid @RequestBody ServiceItemVM vm
    ) {
        return serviceCatalog.update(clinicId, serviceId, vm);
    }
}

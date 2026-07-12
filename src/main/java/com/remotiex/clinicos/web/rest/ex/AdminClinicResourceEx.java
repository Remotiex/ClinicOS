package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AdminClinicOverviewServiceEx;
import com.remotiex.clinicos.service.ex.AdminClinicQueryServiceEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicOverviewDtoEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicRowEx;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Super-admin dashboard endpoint: list / search onboarded clinics.
 *
 * <p>Mounted under {@code /api/admin/**}, which {@code SecurityConfiguration} already restricts to
 * {@code ROLE_ADMIN} — no extra guard needed. Cross-tenant on purpose (platform admin view).
 */
@RestController
@RequestMapping("/api/admin/ex")
public class AdminClinicResourceEx {

    private static final Logger LOG = LoggerFactory.getLogger(AdminClinicResourceEx.class);

    private final AdminClinicQueryServiceEx adminClinicQueryService;
    private final AdminClinicOverviewServiceEx adminClinicOverviewService;

    public AdminClinicResourceEx(
        AdminClinicQueryServiceEx adminClinicQueryService,
        AdminClinicOverviewServiceEx adminClinicOverviewService
    ) {
        this.adminClinicQueryService = adminClinicQueryService;
        this.adminClinicOverviewService = adminClinicOverviewService;
    }

    @GetMapping("/clinics")
    public ResponseEntity<List<AdminClinicRowEx>> listClinics(@RequestParam(required = false) String query) {
        LOG.debug("REST request for admin clinic list (query='{}')", query);
        return ResponseEntity.ok(adminClinicQueryService.listClinics(query));
    }

    @GetMapping("/clinics/{clinicId}/overview")
    public ResponseEntity<AdminClinicOverviewDtoEx> getOverview(@PathVariable Long clinicId) {
        LOG.debug("REST request for admin clinic overview {}", clinicId);
        return ResponseEntity.ok(adminClinicOverviewService.overview(clinicId));
    }
}

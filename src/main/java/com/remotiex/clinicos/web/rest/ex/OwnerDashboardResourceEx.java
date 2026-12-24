package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.OwnerDashboardServiceEx;
import com.remotiex.clinicos.service.ex.dto.OwnerDashboardDtoEx;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Owner's clinic P&amp;L layer (F1: FR-22, FR-51). OWNER only — enforced in {@link OwnerDashboardServiceEx}. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/dashboard")
public class OwnerDashboardResourceEx {

    private final OwnerDashboardServiceEx dashboards;

    public OwnerDashboardResourceEx(OwnerDashboardServiceEx dashboards) {
        this.dashboards = dashboards;
    }

    @GetMapping
    public OwnerDashboardDtoEx dashboard(
        @PathVariable Long clinicId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return dashboards.dashboard(clinicId, from, to);
    }
}

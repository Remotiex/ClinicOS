package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AdminDashboardServiceEx;
import com.remotiex.clinicos.service.ex.dto.AdminDashboardEx;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The management dashboard. {@code SecurityConfigurationEx} lets in admins and management. */
@RestController
@RequestMapping("/api/admin/ex/dashboard")
public class AdminDashboardResourceEx {

    private final AdminDashboardServiceEx dashboard;

    public AdminDashboardResourceEx(AdminDashboardServiceEx dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping
    public AdminDashboardEx get(@RequestParam(defaultValue = "30") int days) {
        return dashboard.recent(days);
    }
}

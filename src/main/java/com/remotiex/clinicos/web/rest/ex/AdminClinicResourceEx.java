package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AdminClinicListServiceEx;
import com.remotiex.clinicos.service.ex.AdminClinicOverviewServiceEx;
import com.remotiex.clinicos.service.ex.AdminMonitoringServiceEx;
import com.remotiex.clinicos.service.ex.AdminSupportServiceEx;
import com.remotiex.clinicos.service.ex.dto.AdminActivityDayEx;
import com.remotiex.clinicos.service.ex.dto.AdminAttentionEx;
import com.remotiex.clinicos.service.ex.dto.AdminAuditEntryEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicFilterEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicOverviewDtoEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicRowEx;
import com.remotiex.clinicos.service.ex.dto.AdminMessageCountsEx;
import com.remotiex.clinicos.service.ex.dto.StaffDtoEx;
import com.remotiex.clinicos.service.ex.dto.TemporaryPasswordEx;
import com.remotiex.clinicos.web.rest.ex.vm.SupportMemberStatusVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportReasonVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The ClinicOS team's console. Reads across clinics on purpose. {@code SecurityConfigurationEx} decides which role
 * may call each path, so a new path is for admins only until it is added there.
 */
@RestController
@RequestMapping("/api/admin/ex")
public class AdminClinicResourceEx {

    private static final int PAGE_SIZE = 20;
    private static final String TOTAL_COUNT = "X-Total-Count";

    private final AdminClinicListServiceEx clinicList;
    private final AdminClinicOverviewServiceEx overviews;
    private final AdminMonitoringServiceEx monitoring;
    private final AdminSupportServiceEx support;

    public AdminClinicResourceEx(
        AdminClinicListServiceEx clinicList,
        AdminClinicOverviewServiceEx overviews,
        AdminMonitoringServiceEx monitoring,
        AdminSupportServiceEx support
    ) {
        this.clinicList = clinicList;
        this.overviews = overviews;
        this.monitoring = monitoring;
        this.support = support;
    }

    @GetMapping("/clinics")
    public ResponseEntity<List<AdminClinicRowEx>> listClinics(
        @RequestParam(required = false) String query,
        @RequestParam(defaultValue = "ALL") AdminClinicFilterEx filter,
        @RequestParam(defaultValue = "0") int page
    ) {
        return paged(clinicList.list(query, filter, pageOf(page)));
    }

    @GetMapping("/clinics/{clinicId}/overview")
    public AdminClinicOverviewDtoEx getOverview(@PathVariable Long clinicId) {
        return overviews.overview(clinicId);
    }

    @GetMapping("/clinics/{clinicId}/activity")
    public List<AdminActivityDayEx> getActivity(@PathVariable Long clinicId, @RequestParam(defaultValue = "30") int days) {
        return monitoring.activity(clinicId, days);
    }

    @GetMapping("/clinics/{clinicId}/audit")
    public ResponseEntity<List<AdminAuditEntryEx>> getAudit(@PathVariable Long clinicId, @RequestParam(defaultValue = "0") int page) {
        return paged(monitoring.audit(clinicId, pageOf(page)));
    }

    @PostMapping("/clinics/{clinicId}/staff/{memberId}/password-reset")
    public TemporaryPasswordEx resetPassword(
        @PathVariable Long clinicId,
        @PathVariable Long memberId,
        @Valid @RequestBody SupportReasonVM vm
    ) {
        return support.resetPassword(clinicId, memberId, vm.reason());
    }

    @PutMapping("/clinics/{clinicId}/staff/{memberId}/status")
    public StaffDtoEx setMemberStatus(
        @PathVariable Long clinicId,
        @PathVariable Long memberId,
        @Valid @RequestBody SupportMemberStatusVM vm
    ) {
        return support.setStatus(clinicId, memberId, vm.status(), vm.reason());
    }

    @GetMapping("/attention")
    public List<AdminAttentionEx> getAttention() {
        return monitoring.attention();
    }

    @GetMapping("/messages")
    public List<AdminMessageCountsEx> getMessages(@RequestParam(defaultValue = "30") int days) {
        return monitoring.messages(days);
    }

    private static Pageable pageOf(int page) {
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE);
    }

    private static <T> ResponseEntity<List<T>> paged(Page<T> page) {
        return ResponseEntity.ok().header(TOTAL_COUNT, String.valueOf(page.getTotalElements())).body(page.getContent());
    }
}

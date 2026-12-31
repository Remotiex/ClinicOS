package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** An owner looking at their clinic's subscription, and choosing a plan before paying for one. */
@Service
@Transactional
public class OwnerSubscriptionServiceEx {

    private final TenantContextEx tenant;
    private final SubscriptionServiceEx service;
    private final SubscriptionQueryServiceEx query;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final EntitlementServiceEx entitlements;
    private final AuditLogRecorderEx audit;

    public OwnerSubscriptionServiceEx(
        TenantContextEx tenant,
        SubscriptionServiceEx service,
        SubscriptionQueryServiceEx query,
        ClinicSubscriptionRepositoryEx subscriptions,
        EntitlementServiceEx entitlements,
        AuditLogRecorderEx audit
    ) {
        this.tenant = tenant;
        this.service = service;
        this.query = query;
        this.subscriptions = subscriptions;
        this.entitlements = entitlements;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public SubscriptionDtoEx get(Long clinicId) {
        tenant.requireOwner(clinicId);
        return query.forOwner(clinicId);
    }

    public SubscriptionDtoEx choosePlan(Long clinicId, Long versionId) {
        ClinicMember owner = tenant.requireOwner(clinicId);
        ClinicSubscription subscription = subscriptions
            .lockByClinic(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This clinic has no subscription"));
        if (!SubscriptionQueryServiceEx.ownerMayChangePlan(subscription)) {
            throw new BadRequestAlertException("Ask the ClinicOS team to change a plan in use", "subscription", "planinuse");
        }
        // Not found also for a custom plan, which was agreed with another clinic, and for a price that has changed meanwhile.
        SubscriptionPlanVersion version = entitlements
            .onSale()
            .stream()
            .filter(v -> v.getId().equals(versionId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not found"));
        String before = subscription.getPlanVersion() == null ? null : "plan=" + SubscriptionServiceEx.code(subscription.getPlanVersion());
        service.changePlan(clinicId, version);
        audit.record(
            subscription.getClinic(),
            owner.getUserProfile(),
            "ClinicSubscription",
            subscription.getId(),
            "PLAN",
            before,
            "plan=" + SubscriptionServiceEx.code(version)
        );
        return query.forOwner(clinicId);
    }
}

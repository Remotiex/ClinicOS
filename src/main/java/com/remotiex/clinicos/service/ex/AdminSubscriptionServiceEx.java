package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.SubscriptionPayment;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminSubscriptionDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportPlanVM;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * What the ClinicOS team does with a clinic's subscription. Every change lands in the clinic's audit log. Guarded by
 * {@code SecurityConfigurationEx}, not by a clinic membership.
 */
@Service
@Transactional
public class AdminSubscriptionServiceEx {

    private static final String SUBSCRIPTION = "ClinicSubscription";

    private final SubscriptionServiceEx service;
    private final SubscriptionQueryServiceEx query;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final EntitlementServiceEx entitlements;
    private final PackageServiceEx packages;
    private final AuditLogRecorderEx audit;
    private final TeamNotifierEx team;

    public AdminSubscriptionServiceEx(
        SubscriptionServiceEx service,
        SubscriptionQueryServiceEx query,
        ClinicSubscriptionRepositoryEx subscriptions,
        EntitlementServiceEx entitlements,
        PackageServiceEx packages,
        AuditLogRecorderEx audit,
        TeamNotifierEx team
    ) {
        this.service = service;
        this.query = query;
        this.subscriptions = subscriptions;
        this.entitlements = entitlements;
        this.packages = packages;
        this.audit = audit;
        this.team = team;
    }

    @Transactional(readOnly = true)
    public AdminSubscriptionDtoEx get(Long clinicId) {
        return query.forTeam(clinicId);
    }

    public AdminSubscriptionDtoEx changePlan(Long clinicId, SupportPlanVM vm) {
        if ((vm.planId() == null) == (vm.custom() == null)) {
            throw new BadRequestAlertException("Choose a plan or describe a custom one", "subscription", "invalidplan");
        }
        SubscriptionPlanVersion version =
            vm.custom() != null
                ? packages.custom(vm.custom())
                : entitlements
                      .onSale()
                      .stream()
                      .filter(v -> v.getId().equals(vm.planId()))
                      .findFirst()
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not found"));
        service.changePlan(clinicId, version);
        return done(
            clinicId,
            "PLAN",
            "plan=" + SubscriptionServiceEx.code(version) + ";price=" + version.getPrice().toPlainString(),
            vm.reason()
        );
    }

    public AdminSubscriptionDtoEx extendTrial(Long clinicId, LocalDate until, String reason) {
        service.extendTrial(clinicId, until);
        return done(clinicId, "EXTEND_TRIAL", "until=" + until, reason);
    }

    public AdminSubscriptionDtoEx comp(Long clinicId, LocalDate until, String reason) {
        service.comp(clinicId, until);
        return done(clinicId, "COMP", "until=" + until, reason);
    }

    public AdminSubscriptionDtoEx cancel(Long clinicId, String reason) {
        service.cancel(clinicId);
        subscriptions.findOneByClinic_Id(clinicId).ifPresent(subscription -> team.cancelled(subscription, reason));
        return done(clinicId, "CANCEL", "cancelled=true", reason);
    }

    public AdminSubscriptionDtoEx resume(Long clinicId, String reason) {
        service.resume(clinicId);
        return done(clinicId, "RESUME", "cancelled=false", reason);
    }

    public AdminSubscriptionDtoEx issueNextInvoice(Long clinicId, String reason) {
        SubscriptionInvoice invoice = service.issueNextInvoice(clinicId);
        return done(clinicId, "INVOICE", describe(invoice), reason);
    }

    public AdminSubscriptionDtoEx voidInvoice(Long clinicId, Long invoiceId, String reason) {
        SubscriptionInvoice invoice = service.voidInvoice(clinicId, invoiceId);
        team.invoiceVoided(invoice, reason);
        return done(clinicId, "VOID_INVOICE", describe(invoice), reason);
    }

    public AdminSubscriptionDtoEx recordPayment(Long clinicId, Long invoiceId, SubscriptionPaymentVM vm) {
        SubscriptionPayment payment = service.recordPayment(clinicId, invoiceId, vm.method(), vm.amount(), vm.reference());
        String after = describe(payment.getInvoice()) + ";method=" + payment.getMethod() + ";reference=" + payment.getReference();
        return done(clinicId, "PAYMENT", after, null);
    }

    private static String describe(SubscriptionInvoice invoice) {
        return "invoice=" + SubscriptionServiceEx.number(invoice) + ";total=" + invoice.getTotalAmount().toPlainString();
    }

    private AdminSubscriptionDtoEx done(Long clinicId, String action, String after, String reason) {
        ClinicSubscription subscription = subscriptions
            .findOneByClinic_Id(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This clinic has no subscription"));
        // The console shows what follows "reason=" as the reason.
        String recorded = reason == null ? after : after + "; reason=" + reason.trim();
        audit.record(subscription.getClinic(), null, SUBSCRIPTION, subscription.getId(), action, null, recorded);
        return query.forTeam(clinicId);
    }
}

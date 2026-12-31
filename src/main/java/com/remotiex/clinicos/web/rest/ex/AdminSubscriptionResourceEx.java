package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AdminSubscriptionServiceEx;
import com.remotiex.clinicos.service.ex.FeatureServiceEx;
import com.remotiex.clinicos.service.ex.PaymobServiceEx;
import com.remotiex.clinicos.service.ex.dto.AdminSubscriptionDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.EntitlementExceptionVM;
import com.remotiex.clinicos.web.rest.ex.vm.ResolveChargeVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportDateVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportPlanVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportReasonVM;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A clinic's subscription in the ClinicOS team's console. {@code SecurityConfigurationEx} decides who may do what. */
@RestController
@RequestMapping("/api/admin/ex/clinics/{clinicId}/subscription")
public class AdminSubscriptionResourceEx {

    private final AdminSubscriptionServiceEx service;
    private final PaymobServiceEx paymob;
    private final FeatureServiceEx features;

    public AdminSubscriptionResourceEx(AdminSubscriptionServiceEx service, PaymobServiceEx paymob, FeatureServiceEx features) {
        this.service = service;
        this.paymob = paymob;
        this.features = features;
    }

    @GetMapping
    public AdminSubscriptionDtoEx get(@PathVariable Long clinicId) {
        return service.get(clinicId);
    }

    @PutMapping("/plan")
    public AdminSubscriptionDtoEx changePlan(@PathVariable Long clinicId, @Valid @RequestBody SupportPlanVM vm) {
        return service.changePlan(clinicId, vm);
    }

    /** Gives one clinic more or less of a feature than its package. */
    @PostMapping("/exceptions")
    public AdminSubscriptionDtoEx addException(@PathVariable Long clinicId, @Valid @RequestBody EntitlementExceptionVM vm) {
        features.addException(clinicId, vm);
        return service.get(clinicId);
    }

    @PostMapping("/exceptions/{exceptionId}/end")
    public AdminSubscriptionDtoEx endException(
        @PathVariable Long clinicId,
        @PathVariable Long exceptionId,
        @Valid @RequestBody SupportReasonVM vm
    ) {
        features.endException(clinicId, exceptionId, vm.reason());
        return service.get(clinicId);
    }

    @PostMapping("/trial")
    public AdminSubscriptionDtoEx extendTrial(@PathVariable Long clinicId, @Valid @RequestBody SupportDateVM vm) {
        return service.extendTrial(clinicId, vm.until(), vm.reason());
    }

    @PostMapping("/comp")
    public AdminSubscriptionDtoEx comp(@PathVariable Long clinicId, @Valid @RequestBody SupportDateVM vm) {
        return service.comp(clinicId, vm.until(), vm.reason());
    }

    @PostMapping("/cancel")
    public AdminSubscriptionDtoEx cancel(@PathVariable Long clinicId, @Valid @RequestBody SupportReasonVM vm) {
        return service.cancel(clinicId, vm.reason());
    }

    @PostMapping("/resume")
    public AdminSubscriptionDtoEx resume(@PathVariable Long clinicId, @Valid @RequestBody SupportReasonVM vm) {
        return service.resume(clinicId, vm.reason());
    }

    @PostMapping("/invoices")
    public AdminSubscriptionDtoEx issueNextInvoice(@PathVariable Long clinicId, @Valid @RequestBody SupportReasonVM vm) {
        return service.issueNextInvoice(clinicId, vm.reason());
    }

    @PostMapping("/invoices/{invoiceId}/void")
    public AdminSubscriptionDtoEx voidInvoice(
        @PathVariable Long clinicId,
        @PathVariable Long invoiceId,
        @Valid @RequestBody SupportReasonVM vm
    ) {
        return service.voidInvoice(clinicId, invoiceId, vm.reason());
    }

    @PostMapping("/invoices/{invoiceId}/payment")
    public AdminSubscriptionDtoEx recordPayment(
        @PathVariable Long clinicId,
        @PathVariable Long invoiceId,
        @Valid @RequestBody SubscriptionPaymentVM vm
    ) {
        return service.recordPayment(clinicId, invoiceId, vm);
    }

    /** Settles a charge that Paymob never reported. */
    @PostMapping("/online-payments/{paymentId}/resolve")
    public AdminSubscriptionDtoEx resolveCharge(
        @PathVariable Long clinicId,
        @PathVariable Long paymentId,
        @Valid @RequestBody ResolveChargeVM vm
    ) {
        paymob.resolveCharge(clinicId, paymentId, vm.charged(), vm.transactionId(), vm.reason());
        return service.get(clinicId);
    }

    @PostMapping("/online-payments/{paymentId}/refunded")
    public AdminSubscriptionDtoEx markRefunded(
        @PathVariable Long clinicId,
        @PathVariable Long paymentId,
        @Valid @RequestBody SupportReasonVM vm
    ) {
        paymob.markRefunded(clinicId, paymentId, vm.reason());
        return service.get(clinicId);
    }
}

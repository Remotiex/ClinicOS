package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.OwnerSubscriptionServiceEx;
import com.remotiex.clinicos.service.ex.PaymobServiceEx;
import com.remotiex.clinicos.service.ex.dto.PaymobCardFormDtoEx;
import com.remotiex.clinicos.service.ex.dto.PaymobPageDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ChoosePlanVM;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** What the clinic pays ClinicOS. Authorization enforced in the service (OWNER of {clinicId}). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/subscription")
public class SubscriptionResourceEx {

    private final OwnerSubscriptionServiceEx service;
    private final PaymobServiceEx paymob;

    public SubscriptionResourceEx(OwnerSubscriptionServiceEx service, PaymobServiceEx paymob) {
        this.service = service;
        this.paymob = paymob;
    }

    @GetMapping
    public SubscriptionDtoEx get(@PathVariable Long clinicId) {
        return service.get(clinicId);
    }

    @PutMapping("/plan")
    public SubscriptionDtoEx choosePlan(@PathVariable Long clinicId, @Valid @RequestBody ChoosePlanVM vm) {
        return service.choosePlan(clinicId, vm.planId());
    }

    /** Paying an invoice on Paymob's page. Nothing is paid until Paymob's callback says so. */
    @PostMapping("/invoices/{invoiceId}/checkout")
    public PaymobPageDtoEx checkout(@PathVariable Long clinicId, @PathVariable Long invoiceId) {
        return new PaymobPageDtoEx(paymob.checkout(clinicId, invoiceId));
    }

    /** Paying an invoice with the default card. The answer's {@code lastAttempt} says what came of it. */
    @PostMapping("/invoices/{invoiceId}/card-payment")
    public SubscriptionDtoEx payWithCard(@PathVariable Long clinicId, @PathVariable Long invoiceId) {
        paymob.payWithCard(clinicId, invoiceId);
        return service.get(clinicId);
    }

    /** Paymob's form for saving a card. Nothing is saved until Paymob's callback brings the card. */
    @PostMapping("/cards")
    public PaymobCardFormDtoEx saveCard(@PathVariable Long clinicId) {
        return paymob.saveCard(clinicId);
    }

    @PutMapping("/cards/{cardId}/default")
    public SubscriptionDtoEx useCard(@PathVariable Long clinicId, @PathVariable Long cardId) {
        paymob.useCard(clinicId, cardId);
        return service.get(clinicId);
    }

    @DeleteMapping("/cards/{cardId}")
    public SubscriptionDtoEx removeCard(@PathVariable Long clinicId, @PathVariable Long cardId) {
        paymob.removeCard(clinicId, cardId);
        return service.get(clinicId);
    }
}

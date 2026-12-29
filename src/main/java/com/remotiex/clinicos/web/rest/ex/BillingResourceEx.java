package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.BillingServiceEx;
import com.remotiex.clinicos.service.ex.CheckoutServiceEx;
import com.remotiex.clinicos.service.ex.PaymentServiceEx;
import com.remotiex.clinicos.service.ex.dto.BillSummaryDtoEx;
import com.remotiex.clinicos.service.ex.dto.PaymentDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddBookingLineVM;
import com.remotiex.clinicos.web.rest.ex.vm.EditPaymentVM;
import com.remotiex.clinicos.web.rest.ex.vm.LinePriceVM;
import com.remotiex.clinicos.web.rest.ex.vm.RecordPaymentVM;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** The checkout screen: what's owed (lines) and what was paid. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}")
public class BillingResourceEx {

    private final BillingServiceEx billing;
    private final PaymentServiceEx payments;
    private final CheckoutServiceEx checkout;

    public BillingResourceEx(BillingServiceEx billing, PaymentServiceEx payments, CheckoutServiceEx checkout) {
        this.checkout = checkout;
        this.billing = billing;
        this.payments = payments;
    }

    /** The bill: lines, total due, total paid, balance. */
    @GetMapping("/bookings/{bookingId}/bill")
    public BillSummaryDtoEx bill(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return billing.summary(clinicId, bookingId);
    }

    /** FR-44: add a service to an open visit, by the desk or the treating doctor. Price frozen now. */
    @PostMapping("/bookings/{bookingId}/lines")
    public ResponseEntity<BillSummaryDtoEx> addLine(
        @PathVariable Long clinicId,
        @PathVariable Long bookingId,
        @Valid @RequestBody AddBookingLineVM vm
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billing.addLine(clinicId, bookingId, vm));
    }

    /** Bill something that was forgotten, once the visit is closed. The patient owes it. */
    @PostMapping("/bookings/{bookingId}/late-lines")
    public ResponseEntity<BillSummaryDtoEx> addAfterDone(
        @PathVariable Long clinicId,
        @PathVariable Long bookingId,
        @Valid @RequestBody AddBookingLineVM vm
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(checkout.addAfterDone(clinicId, bookingId, vm));
    }

    /** The owner or the treating doctor charges another price than the list's. */
    @PutMapping("/bookings/{bookingId}/lines/{lineId}/price")
    public BillSummaryDtoEx setPrice(
        @PathVariable Long clinicId,
        @PathVariable Long bookingId,
        @PathVariable Long lineId,
        @Valid @RequestBody LinePriceVM vm
    ) {
        return billing.setPrice(clinicId, bookingId, lineId, vm);
    }

    /** Only while nothing has been paid — afterwards you edit the payment (corrected receipt). */
    @DeleteMapping("/bookings/{bookingId}/lines/{lineId}")
    public BillSummaryDtoEx removeLine(@PathVariable Long clinicId, @PathVariable Long bookingId, @PathVariable Long lineId) {
        return billing.removeLine(clinicId, bookingId, lineId);
    }

    /** FR-17. Posts the ledger AND system-sends the receipt. Both, always, in one transaction. */
    @PostMapping("/bookings/{bookingId}/payments")
    public ResponseEntity<PaymentDtoEx> pay(
        @PathVariable Long clinicId,
        @PathVariable Long bookingId,
        @Valid @RequestBody RecordPaymentVM vm
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(payments.record(clinicId, bookingId, vm));
    }

    /** FR-59: edit or void (amount=0). Reversal + corrected receipt re-sent. */
    @PutMapping("/payments/{paymentId}")
    public PaymentDtoEx editPayment(@PathVariable Long clinicId, @PathVariable Long paymentId, @Valid @RequestBody EditPaymentVM vm) {
        return payments.edit(clinicId, paymentId, vm);
    }
}

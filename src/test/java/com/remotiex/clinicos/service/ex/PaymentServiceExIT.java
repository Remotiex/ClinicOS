package com.remotiex.clinicos.service.ex;

import org.junit.jupiter.api.Test;

/**
 * How collected money is split and booked: before and after checkout, and around services added late.
 *
 * <p>Checkout has already split the unpaid part with the doctor, so collecting it later must clear the
 * patient's debt and never split the same money again.
 */
class PaymentServiceExIT extends AbstractVisitExIT {

    @Test
    void paidInFullBeforeDone() {
        pay("300");
        done();
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void latePaymentClearsTheDebtWithoutPayingTheDoctorTwice() {
        done();
        assertLedger("0", "300", "180", "120");
        pay("300");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void latePartialPaymentsReduceTheDebt() {
        done();
        pay("100");
        assertLedger("100", "200", "180", "120");
        pay("200");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void correctingUpwardsAfterDoneClearsTheDebt() {
        Long paymentId = pay("280");
        done();
        assertLedger("280", "20", "180", "120");
        correct(paymentId, "300");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void correctingOrVoidingALatePaymentRestoresTheDebt() {
        done();
        Long paymentId = pay("300");
        correct(paymentId, "100");
        assertLedger("100", "200", "180", "120");
        correct(paymentId, "0");
        assertLedger("0", "300", "180", "120");
    }

    @Test
    void correctingDownwardsKeepsTheDebtUntilTheRestIsPaid() {
        Long paymentId = pay("280");
        done();
        correct(paymentId, "100");
        // The 180 taken off the payment is no longer split; the 20 booked at checkout is still owed.
        assertLedger("100", "20", "72", "48");
        pay("200");
        assertLedger("300", "0", "180", "120");
    }

    @Test
    void aServiceAddedAfterAPaymentIsSplitAtItsOwnRate() {
        pay("300");
        addProcedure();
        pay("100");
        // 300 x 60% + 100 x 70%
        assertLedger("400", "0", "250", "150");
    }

    @Test
    void aServiceAddedAfterAPaymentAndLeftUnpaidIsSplitAtItsOwnRate() {
        pay("300");
        addProcedure();
        done();
        assertLedger("300", "100", "250", "150");
        pay("100");
        assertLedger("400", "0", "250", "150");
    }

    @Test
    void partialPaymentsAroundAnAddedServiceEndAtTheRightSplit() {
        pay("200");
        addProcedure();
        pay("50");
        pay("150");
        assertLedger("400", "0", "250", "150");
    }

    @Test
    void voidingAndRetakingAPaymentAroundAnAddedServiceEndsAtTheRightSplit() {
        Long first = pay("300");
        addProcedure();
        pay("100");
        correct(first, "0");
        pay("300");
        assertLedger("400", "0", "250", "150");
    }
}

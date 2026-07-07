package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;
import static com.remotiex.clinicos.domain.PaymentTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Payment.class);
        Payment payment1 = getPaymentSample1();
        Payment payment2 = new Payment();
        assertThat(payment1).isNotEqualTo(payment2);

        payment2.setId(payment1.getId());
        assertThat(payment1).isEqualTo(payment2);

        payment2 = getPaymentSample2();
        assertThat(payment1).isNotEqualTo(payment2);
    }

    @Test
    void clinicTest() {
        Payment payment = getPaymentRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        payment.setClinic(clinicBack);
        assertThat(payment.getClinic()).isEqualTo(clinicBack);

        payment.clinic(null);
        assertThat(payment.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        Payment payment = getPaymentRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        payment.setBooking(bookingBack);
        assertThat(payment.getBooking()).isEqualTo(bookingBack);

        payment.booking(null);
        assertThat(payment.getBooking()).isNull();
    }

    @Test
    void transactionTest() {
        Payment payment = getPaymentRandomSampleGenerator();
        LedgerTransaction ledgerTransactionBack = getLedgerTransactionRandomSampleGenerator();

        payment.setTransaction(ledgerTransactionBack);
        assertThat(payment.getTransaction()).isEqualTo(ledgerTransactionBack);

        payment.transaction(null);
        assertThat(payment.getTransaction()).isNull();
    }

    @Test
    void verifiedByTest() {
        Payment payment = getPaymentRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        payment.setVerifiedBy(userProfileBack);
        assertThat(payment.getVerifiedBy()).isEqualTo(userProfileBack);

        payment.verifiedBy(null);
        assertThat(payment.getVerifiedBy()).isNull();
    }
}

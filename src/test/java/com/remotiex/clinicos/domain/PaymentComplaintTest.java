package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;
import static com.remotiex.clinicos.domain.PaymentComplaintTestSamples.*;
import static com.remotiex.clinicos.domain.ReceiptTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymentComplaintTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymentComplaint.class);
        PaymentComplaint paymentComplaint1 = getPaymentComplaintSample1();
        PaymentComplaint paymentComplaint2 = new PaymentComplaint();
        assertThat(paymentComplaint1).isNotEqualTo(paymentComplaint2);

        paymentComplaint2.setId(paymentComplaint1.getId());
        assertThat(paymentComplaint1).isEqualTo(paymentComplaint2);

        paymentComplaint2 = getPaymentComplaintSample2();
        assertThat(paymentComplaint1).isNotEqualTo(paymentComplaint2);
    }

    @Test
    void clinicTest() {
        PaymentComplaint paymentComplaint = getPaymentComplaintRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        paymentComplaint.setClinic(clinicBack);
        assertThat(paymentComplaint.getClinic()).isEqualTo(clinicBack);

        paymentComplaint.clinic(null);
        assertThat(paymentComplaint.getClinic()).isNull();
    }

    @Test
    void receiptTest() {
        PaymentComplaint paymentComplaint = getPaymentComplaintRandomSampleGenerator();
        Receipt receiptBack = getReceiptRandomSampleGenerator();

        paymentComplaint.setReceipt(receiptBack);
        assertThat(paymentComplaint.getReceipt()).isEqualTo(receiptBack);

        paymentComplaint.receipt(null);
        assertThat(paymentComplaint.getReceipt()).isNull();
    }

    @Test
    void resolvedByTest() {
        PaymentComplaint paymentComplaint = getPaymentComplaintRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        paymentComplaint.setResolvedBy(userProfileBack);
        assertThat(paymentComplaint.getResolvedBy()).isEqualTo(userProfileBack);

        paymentComplaint.resolvedBy(null);
        assertThat(paymentComplaint.getResolvedBy()).isNull();
    }

    @Test
    void resolutionTransactionTest() {
        PaymentComplaint paymentComplaint = getPaymentComplaintRandomSampleGenerator();
        LedgerTransaction ledgerTransactionBack = getLedgerTransactionRandomSampleGenerator();

        paymentComplaint.setResolutionTransaction(ledgerTransactionBack);
        assertThat(paymentComplaint.getResolutionTransaction()).isEqualTo(ledgerTransactionBack);

        paymentComplaint.resolutionTransaction(null);
        assertThat(paymentComplaint.getResolutionTransaction()).isNull();
    }
}

package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMessageTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.PaymentTestSamples.*;
import static com.remotiex.clinicos.domain.ReceiptTestSamples.*;
import static com.remotiex.clinicos.domain.ReceiptTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReceiptTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Receipt.class);
        Receipt receipt1 = getReceiptSample1();
        Receipt receipt2 = new Receipt();
        assertThat(receipt1).isNotEqualTo(receipt2);

        receipt2.setId(receipt1.getId());
        assertThat(receipt1).isEqualTo(receipt2);

        receipt2 = getReceiptSample2();
        assertThat(receipt1).isNotEqualTo(receipt2);
    }

    @Test
    void clinicTest() {
        Receipt receipt = getReceiptRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        receipt.setClinic(clinicBack);
        assertThat(receipt.getClinic()).isEqualTo(clinicBack);

        receipt.clinic(null);
        assertThat(receipt.getClinic()).isNull();
    }

    @Test
    void paymentTest() {
        Receipt receipt = getReceiptRandomSampleGenerator();
        Payment paymentBack = getPaymentRandomSampleGenerator();

        receipt.setPayment(paymentBack);
        assertThat(receipt.getPayment()).isEqualTo(paymentBack);

        receipt.payment(null);
        assertThat(receipt.getPayment()).isNull();
    }

    @Test
    void supersedesReceiptTest() {
        Receipt receipt = getReceiptRandomSampleGenerator();
        Receipt receiptBack = getReceiptRandomSampleGenerator();

        receipt.setSupersedesReceipt(receiptBack);
        assertThat(receipt.getSupersedesReceipt()).isEqualTo(receiptBack);

        receipt.supersedesReceipt(null);
        assertThat(receipt.getSupersedesReceipt()).isNull();
    }

    @Test
    void messageTest() {
        Receipt receipt = getReceiptRandomSampleGenerator();
        ClinicMessage clinicMessageBack = getClinicMessageRandomSampleGenerator();

        receipt.setMessage(clinicMessageBack);
        assertThat(receipt.getMessage()).isEqualTo(clinicMessageBack);

        receipt.message(null);
        assertThat(receipt.getMessage()).isNull();
    }
}

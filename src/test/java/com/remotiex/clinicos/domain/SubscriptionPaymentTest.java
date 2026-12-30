package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.SubscriptionInvoiceTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionPaymentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubscriptionPaymentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubscriptionPayment.class);
        SubscriptionPayment subscriptionPayment1 = getSubscriptionPaymentSample1();
        SubscriptionPayment subscriptionPayment2 = new SubscriptionPayment();
        assertThat(subscriptionPayment1).isNotEqualTo(subscriptionPayment2);

        subscriptionPayment2.setId(subscriptionPayment1.getId());
        assertThat(subscriptionPayment1).isEqualTo(subscriptionPayment2);

        subscriptionPayment2 = getSubscriptionPaymentSample2();
        assertThat(subscriptionPayment1).isNotEqualTo(subscriptionPayment2);
    }

    @Test
    void invoiceTest() {
        SubscriptionPayment subscriptionPayment = getSubscriptionPaymentRandomSampleGenerator();
        SubscriptionInvoice subscriptionInvoiceBack = getSubscriptionInvoiceRandomSampleGenerator();

        subscriptionPayment.setInvoice(subscriptionInvoiceBack);
        assertThat(subscriptionPayment.getInvoice()).isEqualTo(subscriptionInvoiceBack);

        subscriptionPayment.invoice(null);
        assertThat(subscriptionPayment.getInvoice()).isNull();
    }
}

package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicSubscriptionTestSamples.*;
import static com.remotiex.clinicos.domain.PaymobAttemptTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionCardTestSamples.*;
import static com.remotiex.clinicos.domain.SubscriptionInvoiceTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymobAttemptTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymobAttempt.class);
        PaymobAttempt paymobAttempt1 = getPaymobAttemptSample1();
        PaymobAttempt paymobAttempt2 = new PaymobAttempt();
        assertThat(paymobAttempt1).isNotEqualTo(paymobAttempt2);

        paymobAttempt2.setId(paymobAttempt1.getId());
        assertThat(paymobAttempt1).isEqualTo(paymobAttempt2);

        paymobAttempt2 = getPaymobAttemptSample2();
        assertThat(paymobAttempt1).isNotEqualTo(paymobAttempt2);
    }

    @Test
    void subscriptionTest() {
        PaymobAttempt paymobAttempt = getPaymobAttemptRandomSampleGenerator();
        ClinicSubscription clinicSubscriptionBack = getClinicSubscriptionRandomSampleGenerator();

        paymobAttempt.setSubscription(clinicSubscriptionBack);
        assertThat(paymobAttempt.getSubscription()).isEqualTo(clinicSubscriptionBack);

        paymobAttempt.subscription(null);
        assertThat(paymobAttempt.getSubscription()).isNull();
    }

    @Test
    void invoiceTest() {
        PaymobAttempt paymobAttempt = getPaymobAttemptRandomSampleGenerator();
        SubscriptionInvoice subscriptionInvoiceBack = getSubscriptionInvoiceRandomSampleGenerator();

        paymobAttempt.setInvoice(subscriptionInvoiceBack);
        assertThat(paymobAttempt.getInvoice()).isEqualTo(subscriptionInvoiceBack);

        paymobAttempt.invoice(null);
        assertThat(paymobAttempt.getInvoice()).isNull();
    }

    @Test
    void cardTest() {
        PaymobAttempt paymobAttempt = getPaymobAttemptRandomSampleGenerator();
        SubscriptionCard subscriptionCardBack = getSubscriptionCardRandomSampleGenerator();

        paymobAttempt.setCard(subscriptionCardBack);
        assertThat(paymobAttempt.getCard()).isEqualTo(subscriptionCardBack);

        paymobAttempt.card(null);
        assertThat(paymobAttempt.getCard()).isNull();
    }
}

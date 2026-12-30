package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.PaymobCallbackTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymobCallbackTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymobCallback.class);
        PaymobCallback paymobCallback1 = getPaymobCallbackSample1();
        PaymobCallback paymobCallback2 = new PaymobCallback();
        assertThat(paymobCallback1).isNotEqualTo(paymobCallback2);

        paymobCallback2.setId(paymobCallback1.getId());
        assertThat(paymobCallback1).isEqualTo(paymobCallback2);

        paymobCallback2 = getPaymobCallbackSample2();
        assertThat(paymobCallback1).isNotEqualTo(paymobCallback2);
    }
}

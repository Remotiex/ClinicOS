package com.remotiex.clinicos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymentComplaintDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymentComplaintDTO.class);
        PaymentComplaintDTO paymentComplaintDTO1 = new PaymentComplaintDTO();
        paymentComplaintDTO1.setId(1L);
        PaymentComplaintDTO paymentComplaintDTO2 = new PaymentComplaintDTO();
        assertThat(paymentComplaintDTO1).isNotEqualTo(paymentComplaintDTO2);
        paymentComplaintDTO2.setId(paymentComplaintDTO1.getId());
        assertThat(paymentComplaintDTO1).isEqualTo(paymentComplaintDTO2);
        paymentComplaintDTO2.setId(2L);
        assertThat(paymentComplaintDTO1).isNotEqualTo(paymentComplaintDTO2);
        paymentComplaintDTO1.setId(null);
        assertThat(paymentComplaintDTO1).isNotEqualTo(paymentComplaintDTO2);
    }
}

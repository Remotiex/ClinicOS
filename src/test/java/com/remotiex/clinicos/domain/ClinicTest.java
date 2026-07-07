package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Clinic.class);
        Clinic clinic1 = getClinicSample1();
        Clinic clinic2 = new Clinic();
        assertThat(clinic1).isNotEqualTo(clinic2);

        clinic2.setId(clinic1.getId());
        assertThat(clinic1).isEqualTo(clinic2);

        clinic2 = getClinicSample2();
        assertThat(clinic1).isNotEqualTo(clinic2);
    }
}

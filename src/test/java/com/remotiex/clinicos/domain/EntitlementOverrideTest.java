package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.EntitlementOverrideTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EntitlementOverrideTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(EntitlementOverride.class);
        EntitlementOverride entitlementOverride1 = getEntitlementOverrideSample1();
        EntitlementOverride entitlementOverride2 = new EntitlementOverride();
        assertThat(entitlementOverride1).isNotEqualTo(entitlementOverride2);

        entitlementOverride2.setId(entitlementOverride1.getId());
        assertThat(entitlementOverride1).isEqualTo(entitlementOverride2);

        entitlementOverride2 = getEntitlementOverrideSample2();
        assertThat(entitlementOverride1).isNotEqualTo(entitlementOverride2);
    }

    @Test
    void clinicTest() {
        EntitlementOverride entitlementOverride = getEntitlementOverrideRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        entitlementOverride.setClinic(clinicBack);
        assertThat(entitlementOverride.getClinic()).isEqualTo(clinicBack);

        entitlementOverride.clinic(null);
        assertThat(entitlementOverride.getClinic()).isNull();
    }
}

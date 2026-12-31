package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.AppReleaseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AppReleaseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AppRelease.class);
        AppRelease appRelease1 = getAppReleaseSample1();
        AppRelease appRelease2 = new AppRelease();
        assertThat(appRelease1).isNotEqualTo(appRelease2);

        appRelease2.setId(appRelease1.getId());
        assertThat(appRelease1).isEqualTo(appRelease2);

        appRelease2 = getAppReleaseSample2();
        assertThat(appRelease1).isNotEqualTo(appRelease2);
    }
}

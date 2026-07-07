package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ExternalLocationTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ExternalLocationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ExternalLocation.class);
        ExternalLocation externalLocation1 = getExternalLocationSample1();
        ExternalLocation externalLocation2 = new ExternalLocation();
        assertThat(externalLocation1).isNotEqualTo(externalLocation2);

        externalLocation2.setId(externalLocation1.getId());
        assertThat(externalLocation1).isEqualTo(externalLocation2);

        externalLocation2 = getExternalLocationSample2();
        assertThat(externalLocation1).isNotEqualTo(externalLocation2);
    }

    @Test
    void ownerProfileTest() {
        ExternalLocation externalLocation = getExternalLocationRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        externalLocation.setOwnerProfile(userProfileBack);
        assertThat(externalLocation.getOwnerProfile()).isEqualTo(userProfileBack);

        externalLocation.ownerProfile(null);
        assertThat(externalLocation.getOwnerProfile()).isNull();
    }
}

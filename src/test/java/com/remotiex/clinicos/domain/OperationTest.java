package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ExternalLocationTestSamples.*;
import static com.remotiex.clinicos.domain.OperationTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OperationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Operation.class);
        Operation operation1 = getOperationSample1();
        Operation operation2 = new Operation();
        assertThat(operation1).isNotEqualTo(operation2);

        operation2.setId(operation1.getId());
        assertThat(operation1).isEqualTo(operation2);

        operation2 = getOperationSample2();
        assertThat(operation1).isNotEqualTo(operation2);
    }

    @Test
    void ownerProfileTest() {
        Operation operation = getOperationRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        operation.setOwnerProfile(userProfileBack);
        assertThat(operation.getOwnerProfile()).isEqualTo(userProfileBack);

        operation.ownerProfile(null);
        assertThat(operation.getOwnerProfile()).isNull();
    }

    @Test
    void locationTest() {
        Operation operation = getOperationRandomSampleGenerator();
        ExternalLocation externalLocationBack = getExternalLocationRandomSampleGenerator();

        operation.setLocation(externalLocationBack);
        assertThat(operation.getLocation()).isEqualTo(externalLocationBack);

        operation.location(null);
        assertThat(operation.getLocation()).isNull();
    }
}

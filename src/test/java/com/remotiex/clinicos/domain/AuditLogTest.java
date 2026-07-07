package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.AuditLogTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AuditLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AuditLog.class);
        AuditLog auditLog1 = getAuditLogSample1();
        AuditLog auditLog2 = new AuditLog();
        assertThat(auditLog1).isNotEqualTo(auditLog2);

        auditLog2.setId(auditLog1.getId());
        assertThat(auditLog1).isEqualTo(auditLog2);

        auditLog2 = getAuditLogSample2();
        assertThat(auditLog1).isNotEqualTo(auditLog2);
    }

    @Test
    void clinicTest() {
        AuditLog auditLog = getAuditLogRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        auditLog.setClinic(clinicBack);
        assertThat(auditLog.getClinic()).isEqualTo(clinicBack);

        auditLog.clinic(null);
        assertThat(auditLog.getClinic()).isNull();
    }

    @Test
    void actorUserTest() {
        AuditLog auditLog = getAuditLogRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        auditLog.setActorUser(userProfileBack);
        assertThat(auditLog.getActorUser()).isEqualTo(userProfileBack);

        auditLog.actorUser(null);
        assertThat(auditLog.getActorUser()).isNull();
    }
}

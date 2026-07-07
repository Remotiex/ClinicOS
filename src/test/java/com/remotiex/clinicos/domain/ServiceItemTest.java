package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.ServiceItemTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ServiceItemTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ServiceItem.class);
        ServiceItem serviceItem1 = getServiceItemSample1();
        ServiceItem serviceItem2 = new ServiceItem();
        assertThat(serviceItem1).isNotEqualTo(serviceItem2);

        serviceItem2.setId(serviceItem1.getId());
        assertThat(serviceItem1).isEqualTo(serviceItem2);

        serviceItem2 = getServiceItemSample2();
        assertThat(serviceItem1).isNotEqualTo(serviceItem2);
    }

    @Test
    void clinicTest() {
        ServiceItem serviceItem = getServiceItemRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        serviceItem.setClinic(clinicBack);
        assertThat(serviceItem.getClinic()).isEqualTo(clinicBack);

        serviceItem.clinic(null);
        assertThat(serviceItem.getClinic()).isNull();
    }

    @Test
    void doctorMemberTest() {
        ServiceItem serviceItem = getServiceItemRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        serviceItem.setDoctorMember(clinicMemberBack);
        assertThat(serviceItem.getDoctorMember()).isEqualTo(clinicMemberBack);

        serviceItem.doctorMember(null);
        assertThat(serviceItem.getDoctorMember()).isNull();
    }
}

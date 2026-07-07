package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicMessageTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ClinicMessageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ClinicMessage.class);
        ClinicMessage clinicMessage1 = getClinicMessageSample1();
        ClinicMessage clinicMessage2 = new ClinicMessage();
        assertThat(clinicMessage1).isNotEqualTo(clinicMessage2);

        clinicMessage2.setId(clinicMessage1.getId());
        assertThat(clinicMessage1).isEqualTo(clinicMessage2);

        clinicMessage2 = getClinicMessageSample2();
        assertThat(clinicMessage1).isNotEqualTo(clinicMessage2);
    }

    @Test
    void clinicTest() {
        ClinicMessage clinicMessage = getClinicMessageRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        clinicMessage.setClinic(clinicBack);
        assertThat(clinicMessage.getClinic()).isEqualTo(clinicBack);

        clinicMessage.clinic(null);
        assertThat(clinicMessage.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        ClinicMessage clinicMessage = getClinicMessageRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        clinicMessage.setBooking(bookingBack);
        assertThat(clinicMessage.getBooking()).isEqualTo(bookingBack);

        clinicMessage.booking(null);
        assertThat(clinicMessage.getBooking()).isNull();
    }
}

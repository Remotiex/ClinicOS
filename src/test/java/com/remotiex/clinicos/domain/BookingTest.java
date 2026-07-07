package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicPolicyTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.PatientAccountTestSamples.*;
import static com.remotiex.clinicos.domain.PatientProfileTestSamples.*;
import static com.remotiex.clinicos.domain.ServiceItemTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BookingTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Booking.class);
        Booking booking1 = getBookingSample1();
        Booking booking2 = new Booking();
        assertThat(booking1).isNotEqualTo(booking2);

        booking2.setId(booking1.getId());
        assertThat(booking1).isEqualTo(booking2);

        booking2 = getBookingSample2();
        assertThat(booking1).isNotEqualTo(booking2);
    }

    @Test
    void clinicTest() {
        Booking booking = getBookingRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        booking.setClinic(clinicBack);
        assertThat(booking.getClinic()).isEqualTo(clinicBack);

        booking.clinic(null);
        assertThat(booking.getClinic()).isNull();
    }

    @Test
    void shiftInstanceTest() {
        Booking booking = getBookingRandomSampleGenerator();
        ShiftInstance shiftInstanceBack = getShiftInstanceRandomSampleGenerator();

        booking.setShiftInstance(shiftInstanceBack);
        assertThat(booking.getShiftInstance()).isEqualTo(shiftInstanceBack);

        booking.shiftInstance(null);
        assertThat(booking.getShiftInstance()).isNull();
    }

    @Test
    void profileTest() {
        Booking booking = getBookingRandomSampleGenerator();
        PatientProfile patientProfileBack = getPatientProfileRandomSampleGenerator();

        booking.setProfile(patientProfileBack);
        assertThat(booking.getProfile()).isEqualTo(patientProfileBack);

        booking.profile(null);
        assertThat(booking.getProfile()).isNull();
    }

    @Test
    void accountTest() {
        Booking booking = getBookingRandomSampleGenerator();
        PatientAccount patientAccountBack = getPatientAccountRandomSampleGenerator();

        booking.setAccount(patientAccountBack);
        assertThat(booking.getAccount()).isEqualTo(patientAccountBack);

        booking.account(null);
        assertThat(booking.getAccount()).isNull();
    }

    @Test
    void visitTypeServiceTest() {
        Booking booking = getBookingRandomSampleGenerator();
        ServiceItem serviceItemBack = getServiceItemRandomSampleGenerator();

        booking.setVisitTypeService(serviceItemBack);
        assertThat(booking.getVisitTypeService()).isEqualTo(serviceItemBack);

        booking.visitTypeService(null);
        assertThat(booking.getVisitTypeService()).isNull();
    }

    @Test
    void parentBookingTest() {
        Booking booking = getBookingRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        booking.setParentBooking(bookingBack);
        assertThat(booking.getParentBooking()).isEqualTo(bookingBack);

        booking.parentBooking(null);
        assertThat(booking.getParentBooking()).isNull();
    }

    @Test
    void policyVersionTest() {
        Booking booking = getBookingRandomSampleGenerator();
        ClinicPolicy clinicPolicyBack = getClinicPolicyRandomSampleGenerator();

        booking.setPolicyVersion(clinicPolicyBack);
        assertThat(booking.getPolicyVersion()).isEqualTo(clinicPolicyBack);

        booking.policyVersion(null);
        assertThat(booking.getPolicyVersion()).isNull();
    }
}

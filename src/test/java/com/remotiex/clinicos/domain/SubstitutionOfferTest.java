package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicMemberTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;
import static com.remotiex.clinicos.domain.SubstitutionOfferTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SubstitutionOfferTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SubstitutionOffer.class);
        SubstitutionOffer substitutionOffer1 = getSubstitutionOfferSample1();
        SubstitutionOffer substitutionOffer2 = new SubstitutionOffer();
        assertThat(substitutionOffer1).isNotEqualTo(substitutionOffer2);

        substitutionOffer2.setId(substitutionOffer1.getId());
        assertThat(substitutionOffer1).isEqualTo(substitutionOffer2);

        substitutionOffer2 = getSubstitutionOfferSample2();
        assertThat(substitutionOffer1).isNotEqualTo(substitutionOffer2);
    }

    @Test
    void clinicTest() {
        SubstitutionOffer substitutionOffer = getSubstitutionOfferRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        substitutionOffer.setClinic(clinicBack);
        assertThat(substitutionOffer.getClinic()).isEqualTo(clinicBack);

        substitutionOffer.clinic(null);
        assertThat(substitutionOffer.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        SubstitutionOffer substitutionOffer = getSubstitutionOfferRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        substitutionOffer.setBooking(bookingBack);
        assertThat(substitutionOffer.getBooking()).isEqualTo(bookingBack);

        substitutionOffer.booking(null);
        assertThat(substitutionOffer.getBooking()).isNull();
    }

    @Test
    void shiftInstanceTest() {
        SubstitutionOffer substitutionOffer = getSubstitutionOfferRandomSampleGenerator();
        ShiftInstance shiftInstanceBack = getShiftInstanceRandomSampleGenerator();

        substitutionOffer.setShiftInstance(shiftInstanceBack);
        assertThat(substitutionOffer.getShiftInstance()).isEqualTo(shiftInstanceBack);

        substitutionOffer.shiftInstance(null);
        assertThat(substitutionOffer.getShiftInstance()).isNull();
    }

    @Test
    void substituteMemberTest() {
        SubstitutionOffer substitutionOffer = getSubstitutionOfferRandomSampleGenerator();
        ClinicMember clinicMemberBack = getClinicMemberRandomSampleGenerator();

        substitutionOffer.setSubstituteMember(clinicMemberBack);
        assertThat(substitutionOffer.getSubstituteMember()).isEqualTo(clinicMemberBack);

        substitutionOffer.substituteMember(null);
        assertThat(substitutionOffer.getSubstituteMember()).isNull();
    }
}

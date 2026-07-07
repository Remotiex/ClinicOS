package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingLineTestSamples.*;
import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.ServiceItemTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BookingLineTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BookingLine.class);
        BookingLine bookingLine1 = getBookingLineSample1();
        BookingLine bookingLine2 = new BookingLine();
        assertThat(bookingLine1).isNotEqualTo(bookingLine2);

        bookingLine2.setId(bookingLine1.getId());
        assertThat(bookingLine1).isEqualTo(bookingLine2);

        bookingLine2 = getBookingLineSample2();
        assertThat(bookingLine1).isNotEqualTo(bookingLine2);
    }

    @Test
    void clinicTest() {
        BookingLine bookingLine = getBookingLineRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        bookingLine.setClinic(clinicBack);
        assertThat(bookingLine.getClinic()).isEqualTo(clinicBack);

        bookingLine.clinic(null);
        assertThat(bookingLine.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        BookingLine bookingLine = getBookingLineRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        bookingLine.setBooking(bookingBack);
        assertThat(bookingLine.getBooking()).isEqualTo(bookingBack);

        bookingLine.booking(null);
        assertThat(bookingLine.getBooking()).isNull();
    }

    @Test
    void serviceItemTest() {
        BookingLine bookingLine = getBookingLineRandomSampleGenerator();
        ServiceItem serviceItemBack = getServiceItemRandomSampleGenerator();

        bookingLine.setServiceItem(serviceItemBack);
        assertThat(bookingLine.getServiceItem()).isEqualTo(serviceItemBack);

        bookingLine.serviceItem(null);
        assertThat(bookingLine.getServiceItem()).isNull();
    }

    @Test
    void addedByTest() {
        BookingLine bookingLine = getBookingLineRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        bookingLine.setAddedBy(userProfileBack);
        assertThat(bookingLine.getAddedBy()).isEqualTo(userProfileBack);

        bookingLine.addedBy(null);
        assertThat(bookingLine.getAddedBy()).isNull();
    }
}

package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingEventTestSamples.*;
import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BookingEventTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BookingEvent.class);
        BookingEvent bookingEvent1 = getBookingEventSample1();
        BookingEvent bookingEvent2 = new BookingEvent();
        assertThat(bookingEvent1).isNotEqualTo(bookingEvent2);

        bookingEvent2.setId(bookingEvent1.getId());
        assertThat(bookingEvent1).isEqualTo(bookingEvent2);

        bookingEvent2 = getBookingEventSample2();
        assertThat(bookingEvent1).isNotEqualTo(bookingEvent2);
    }

    @Test
    void clinicTest() {
        BookingEvent bookingEvent = getBookingEventRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        bookingEvent.setClinic(clinicBack);
        assertThat(bookingEvent.getClinic()).isEqualTo(clinicBack);

        bookingEvent.clinic(null);
        assertThat(bookingEvent.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        BookingEvent bookingEvent = getBookingEventRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        bookingEvent.setBooking(bookingBack);
        assertThat(bookingEvent.getBooking()).isEqualTo(bookingBack);

        bookingEvent.booking(null);
        assertThat(bookingEvent.getBooking()).isNull();
    }

    @Test
    void actorUserTest() {
        BookingEvent bookingEvent = getBookingEventRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        bookingEvent.setActorUser(userProfileBack);
        assertThat(bookingEvent.getActorUser()).isEqualTo(userProfileBack);

        bookingEvent.actorUser(null);
        assertThat(bookingEvent.getActorUser()).isNull();
    }
}

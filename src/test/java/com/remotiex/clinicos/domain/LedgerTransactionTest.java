package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.BookingTestSamples.*;
import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;
import static com.remotiex.clinicos.domain.ShiftInstanceTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LedgerTransactionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LedgerTransaction.class);
        LedgerTransaction ledgerTransaction1 = getLedgerTransactionSample1();
        LedgerTransaction ledgerTransaction2 = new LedgerTransaction();
        assertThat(ledgerTransaction1).isNotEqualTo(ledgerTransaction2);

        ledgerTransaction2.setId(ledgerTransaction1.getId());
        assertThat(ledgerTransaction1).isEqualTo(ledgerTransaction2);

        ledgerTransaction2 = getLedgerTransactionSample2();
        assertThat(ledgerTransaction1).isNotEqualTo(ledgerTransaction2);
    }

    @Test
    void clinicTest() {
        LedgerTransaction ledgerTransaction = getLedgerTransactionRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        ledgerTransaction.setClinic(clinicBack);
        assertThat(ledgerTransaction.getClinic()).isEqualTo(clinicBack);

        ledgerTransaction.clinic(null);
        assertThat(ledgerTransaction.getClinic()).isNull();
    }

    @Test
    void bookingTest() {
        LedgerTransaction ledgerTransaction = getLedgerTransactionRandomSampleGenerator();
        Booking bookingBack = getBookingRandomSampleGenerator();

        ledgerTransaction.setBooking(bookingBack);
        assertThat(ledgerTransaction.getBooking()).isEqualTo(bookingBack);

        ledgerTransaction.booking(null);
        assertThat(ledgerTransaction.getBooking()).isNull();
    }

    @Test
    void shiftInstanceTest() {
        LedgerTransaction ledgerTransaction = getLedgerTransactionRandomSampleGenerator();
        ShiftInstance shiftInstanceBack = getShiftInstanceRandomSampleGenerator();

        ledgerTransaction.setShiftInstance(shiftInstanceBack);
        assertThat(ledgerTransaction.getShiftInstance()).isEqualTo(shiftInstanceBack);

        ledgerTransaction.shiftInstance(null);
        assertThat(ledgerTransaction.getShiftInstance()).isNull();
    }

    @Test
    void reversesTransactionTest() {
        LedgerTransaction ledgerTransaction = getLedgerTransactionRandomSampleGenerator();
        LedgerTransaction ledgerTransactionBack = getLedgerTransactionRandomSampleGenerator();

        ledgerTransaction.setReversesTransaction(ledgerTransactionBack);
        assertThat(ledgerTransaction.getReversesTransaction()).isEqualTo(ledgerTransactionBack);

        ledgerTransaction.reversesTransaction(null);
        assertThat(ledgerTransaction.getReversesTransaction()).isNull();
    }

    @Test
    void createdByTest() {
        LedgerTransaction ledgerTransaction = getLedgerTransactionRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        ledgerTransaction.setCreatedBy(userProfileBack);
        assertThat(ledgerTransaction.getCreatedBy()).isEqualTo(userProfileBack);

        ledgerTransaction.createdBy(null);
        assertThat(ledgerTransaction.getCreatedBy()).isNull();
    }
}

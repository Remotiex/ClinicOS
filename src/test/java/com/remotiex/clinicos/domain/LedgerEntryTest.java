package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.ClinicTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerAccountTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerEntryTestSamples.*;
import static com.remotiex.clinicos.domain.LedgerTransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LedgerEntryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LedgerEntry.class);
        LedgerEntry ledgerEntry1 = getLedgerEntrySample1();
        LedgerEntry ledgerEntry2 = new LedgerEntry();
        assertThat(ledgerEntry1).isNotEqualTo(ledgerEntry2);

        ledgerEntry2.setId(ledgerEntry1.getId());
        assertThat(ledgerEntry1).isEqualTo(ledgerEntry2);

        ledgerEntry2 = getLedgerEntrySample2();
        assertThat(ledgerEntry1).isNotEqualTo(ledgerEntry2);
    }

    @Test
    void clinicTest() {
        LedgerEntry ledgerEntry = getLedgerEntryRandomSampleGenerator();
        Clinic clinicBack = getClinicRandomSampleGenerator();

        ledgerEntry.setClinic(clinicBack);
        assertThat(ledgerEntry.getClinic()).isEqualTo(clinicBack);

        ledgerEntry.clinic(null);
        assertThat(ledgerEntry.getClinic()).isNull();
    }

    @Test
    void transactionTest() {
        LedgerEntry ledgerEntry = getLedgerEntryRandomSampleGenerator();
        LedgerTransaction ledgerTransactionBack = getLedgerTransactionRandomSampleGenerator();

        ledgerEntry.setTransaction(ledgerTransactionBack);
        assertThat(ledgerEntry.getTransaction()).isEqualTo(ledgerTransactionBack);

        ledgerEntry.transaction(null);
        assertThat(ledgerEntry.getTransaction()).isNull();
    }

    @Test
    void accountTest() {
        LedgerEntry ledgerEntry = getLedgerEntryRandomSampleGenerator();
        LedgerAccount ledgerAccountBack = getLedgerAccountRandomSampleGenerator();

        ledgerEntry.setAccount(ledgerAccountBack);
        assertThat(ledgerEntry.getAccount()).isEqualTo(ledgerAccountBack);

        ledgerEntry.account(null);
        assertThat(ledgerEntry.getAccount()).isNull();
    }
}

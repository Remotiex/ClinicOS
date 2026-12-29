package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.repository.ex.CompensationAgreementRepositoryEx;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Posts the month's salaries soon after it ends. Hourly, so a missed run is caught up an hour later. */
@Component
public class SalaryJobEx {

    private static final Logger LOG = LoggerFactory.getLogger(SalaryJobEx.class);

    private final CompensationAgreementRepositoryEx agreements;
    private final SalaryServiceEx salaries;
    private final ClinicClockEx clock;

    public SalaryJobEx(CompensationAgreementRepositoryEx agreements, SalaryServiceEx salaries, ClinicClockEx clock) {
        this.agreements = agreements;
        this.salaries = salaries;
        this.clock = clock;
    }

    @Scheduled(cron = "0 20 * * * *")
    public void run() {
        LocalDate today = clock.today();
        for (Long doctor : agreements.doctorsPaidBy(List.of(CompModel.SALARY, CompModel.HYBRID))) {
            try {
                salaries.accrue(doctor, today);
            } catch (RuntimeException e) {
                LOG.error("Could not post the salary of clinic member {}", doctor, e);
            }
        }
    }
}

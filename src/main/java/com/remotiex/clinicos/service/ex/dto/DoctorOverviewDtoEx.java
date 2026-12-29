package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** One doctor's clinics side by side. Clinics settle separately, so nothing here is added up across them. */
public record DoctorOverviewDtoEx(List<ShiftDtoEx> shifts, List<EarningsDtoEx> clinics) {
    public record ShiftDtoEx(Long id, Long clinicId, String clinicName, LocalDate date, String startTime, String endTime, long booked) {}

    /**
     * @param earned what the doctor earned this month, before rent and payouts
     * @param balance what the clinic owes the doctor now; negative when the doctor owes the clinic
     */
    public record EarningsDtoEx(Long clinicId, String clinicName, BigDecimal earned, BigDecimal balance) {}
}

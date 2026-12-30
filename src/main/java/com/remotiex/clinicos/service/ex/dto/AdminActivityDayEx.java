package com.remotiex.clinicos.service.ex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One clinic-local day in counts. {@code cashDifference} is null while the day isn't closed. */
public record AdminActivityDayEx(LocalDate date, long bookings, long visits, long noShows, long payments, BigDecimal cashDifference) {}

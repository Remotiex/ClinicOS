package com.remotiex.clinicos.service.ex.dto;

import java.time.Instant;

public record SubscriptionSettingsDtoEx(int trialDays, int graceDays, Instant updatedAt, String updatedBy) {}

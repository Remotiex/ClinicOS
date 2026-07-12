package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;

public record ClinicSettingsDtoEx(
    Long clinicId,
    String name,
    String slug,
    String specialty,
    String address,
    String phone,
    String whatsappNumber,
    ConfirmationMode confirmationMode,
    QueuePolicy queuePolicy,
    FirstVisitFeeScope firstVisitFeeScope,
    Integer pendingTtlMinutes,
    Integer noShowAutoHours
) {}

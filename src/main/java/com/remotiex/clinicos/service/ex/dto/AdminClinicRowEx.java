package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;

/**
 * A row in the super-admin "onboarded clinics" dashboard: the clinic plus its OWNER's identity.
 */
public record AdminClinicRowEx(
    Long clinicId,
    String name,
    String slug,
    String specialty,
    String address,
    ConfirmationMode confirmationMode,
    QueuePolicy queuePolicy,
    String ownerFullName,
    String ownerPhone
) {}

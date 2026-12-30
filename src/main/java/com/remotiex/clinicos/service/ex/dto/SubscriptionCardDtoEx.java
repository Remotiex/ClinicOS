package com.remotiex.clinicos.service.ex.dto;

/** A card saved for paying ClinicOS. The default one is charged for renewals. */
public record SubscriptionCardDtoEx(Long id, String lastFour, String brand, boolean isDefault) {}

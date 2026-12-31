package com.remotiex.clinicos.service.ex.dto;

/** One clinic's messages in a period. {@code waiting} covers everything not handed to a provider yet. */
public record AdminMessageCountsEx(Long clinicId, String clinicName, long waiting, long sent, long delivered, long failed) {}

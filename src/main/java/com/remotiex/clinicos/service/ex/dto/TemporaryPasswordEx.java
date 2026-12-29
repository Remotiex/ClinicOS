package com.remotiex.clinicos.service.ex.dto;

/** Shown once to the team member who asked for it, to pass on. */
public record TemporaryPasswordEx(String phone, String temporaryPassword) {}

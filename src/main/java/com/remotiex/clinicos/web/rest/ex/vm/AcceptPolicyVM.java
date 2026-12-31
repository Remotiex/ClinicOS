package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotNull;

/** @param version the policy that was on the patient's screen */
public record AcceptPolicyVM(@NotNull Integer version) {}

package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.*;

/** What the team saw in Paymob's dashboard. {@code transactionId} is needed when the card was charged. */
public record ResolveChargeVM(@NotNull Boolean charged, @Size(max = 40) String transactionId, @NotBlank @Size(max = 200) String reason) {}

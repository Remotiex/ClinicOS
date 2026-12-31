package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PackageSaleVM(boolean onSale, @NotBlank @Size(max = 200) String reason) {}

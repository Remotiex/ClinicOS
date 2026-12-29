package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChooseStaffPasswordVM(@NotBlank @Size(min = 12, max = 72) String newPassword) {
    /** Keeps the password out of logs: a record prints its fields. */
    @Override
    public String toString() {
        return "ChooseStaffPasswordVM[]";
    }
}

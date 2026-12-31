package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.service.ex.dto.StaffRoleEx;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The login starts with a letter, so it can never take a clinic user's phone number. */
public record CreateStaffAccountVM(
    @NotNull @Size(min = 3, max = 50) @Pattern(regexp = "[a-zA-Z][a-zA-Z0-9._-]*") String login,
    @NotBlank @Size(max = 50) String name,
    @NotNull StaffRoleEx role
) {}

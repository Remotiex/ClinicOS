package com.remotiex.clinicos.security.ex;

/**
 * Authorities of the ClinicOS team, next to the generated {@code ROLE_ADMIN}. Clinic roles are not here:
 * those come from {@code ClinicMember}.
 *
 * <p>A {@code _PENDING} authority belongs to a staff account that still has its temporary password. It opens
 * nothing except choosing a new password, which swaps it for the real one.
 */
public final class AuthoritiesConstantsEx {

    public static final String OPS = "ROLE_OPS";

    public static final String MANAGEMENT = "ROLE_MANAGEMENT";

    public static final String ADMIN_PENDING = "ROLE_ADMIN_PENDING";

    public static final String OPS_PENDING = "ROLE_OPS_PENDING";

    public static final String MANAGEMENT_PENDING = "ROLE_MANAGEMENT_PENDING";

    private AuthoritiesConstantsEx() {}
}

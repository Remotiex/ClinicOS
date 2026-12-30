package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.security.ex.AuthoritiesConstantsEx;

/** What a member of the ClinicOS team may do. */
public enum StaffRoleEx {
    ADMIN(AuthoritiesConstants.ADMIN, AuthoritiesConstantsEx.ADMIN_PENDING),
    OPS(AuthoritiesConstantsEx.OPS, AuthoritiesConstantsEx.OPS_PENDING),
    MANAGEMENT(AuthoritiesConstantsEx.MANAGEMENT, AuthoritiesConstantsEx.MANAGEMENT_PENDING);

    private final String authority;
    private final String pendingAuthority;

    StaffRoleEx(String authority, String pendingAuthority) {
        this.authority = authority;
        this.pendingAuthority = pendingAuthority;
    }

    public String authority() {
        return authority;
    }

    /** Held instead of {@link #authority()} until the temporary password is replaced. */
    public String pendingAuthority() {
        return pendingAuthority;
    }
}

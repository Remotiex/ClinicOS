package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import jakarta.validation.constraints.NotNull;

/** Activate / deactivate a staff member (FR-49: deactivate, never delete). */
public class StaffStatusVM {

    @NotNull
    private MemberStatus status;

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }
}

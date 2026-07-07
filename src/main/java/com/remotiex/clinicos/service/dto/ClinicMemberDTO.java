package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ClinicMember} entity.
 */
@Schema(description = "A user's role in one clinic. Same person can hold roles in many clinics (FR-55).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicMemberDTO implements Serializable {

    private Long id;

    @NotNull
    private MemberRole role;

    @NotNull
    private MemberStatus status;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private UserProfileDTO userProfile;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public UserProfileDTO getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfileDTO userProfile) {
        this.userProfile = userProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClinicMemberDTO)) {
            return false;
        }

        ClinicMemberDTO clinicMemberDTO = (ClinicMemberDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clinicMemberDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicMemberDTO{" +
            "id=" + getId() +
            ", role='" + getRole() + "'" +
            ", status='" + getStatus() + "'" +
            ", clinic=" + getClinic() +
            ", userProfile=" + getUserProfile() +
            "}";
    }
}

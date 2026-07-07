package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.LedgerAccount} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerAccountDTO implements Serializable {

    private Long id;

    @NotNull
    private LedgerAccountType type;

    @NotNull
    private ClinicDTO clinic;

    private ClinicMemberDTO doctorMember;

    private PatientAccountDTO patientAccount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LedgerAccountType getType() {
        return type;
    }

    public void setType(LedgerAccountType type) {
        this.type = type;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public ClinicMemberDTO getDoctorMember() {
        return doctorMember;
    }

    public void setDoctorMember(ClinicMemberDTO doctorMember) {
        this.doctorMember = doctorMember;
    }

    public PatientAccountDTO getPatientAccount() {
        return patientAccount;
    }

    public void setPatientAccount(PatientAccountDTO patientAccount) {
        this.patientAccount = patientAccount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LedgerAccountDTO)) {
            return false;
        }

        LedgerAccountDTO ledgerAccountDTO = (LedgerAccountDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ledgerAccountDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerAccountDTO{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", clinic=" + getClinic() +
            ", doctorMember=" + getDoctorMember() +
            ", patientAccount=" + getPatientAccount() +
            "}";
    }
}

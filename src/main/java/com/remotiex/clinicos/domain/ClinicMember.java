package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A user's role in one clinic. Same person can hold roles in many clinics (FR-55).
 */
@Schema(description = "A user's role in one clinic. Same person can hold roles in many clinics (FR-55).")
@Entity
@Table(name = "clinic_member")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicMember implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private MemberRole role;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MemberStatus status;

    /**
     * Only for an OWNER: they are also a doctor here, with shifts and prices. What they bring in is the clinic's.
     */
    @Schema(description = "Only for an OWNER: they are also a doctor here, with shifts and prices. What they bring in is the clinic's.")
    @Column(name = "treats_patients")
    private Boolean treatsPatients;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile userProfile;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ClinicMember id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MemberRole getRole() {
        return this.role;
    }

    public ClinicMember role(MemberRole role) {
        this.setRole(role);
        return this;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public MemberStatus getStatus() {
        return this.status;
    }

    public ClinicMember status(MemberStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public Boolean getTreatsPatients() {
        return this.treatsPatients;
    }

    public ClinicMember treatsPatients(Boolean treatsPatients) {
        this.setTreatsPatients(treatsPatients);
        return this;
    }

    public void setTreatsPatients(Boolean treatsPatients) {
        this.treatsPatients = treatsPatients;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public ClinicMember clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public UserProfile getUserProfile() {
        return this.userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public ClinicMember userProfile(UserProfile userProfile) {
        this.setUserProfile(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClinicMember)) {
            return false;
        }
        return getId() != null && getId().equals(((ClinicMember) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicMember{" +
            "id=" + getId() +
            ", role='" + getRole() + "'" +
            ", status='" + getStatus() + "'" +
            ", treatsPatients='" + getTreatsPatients() + "'" +
            "}";
    }
}

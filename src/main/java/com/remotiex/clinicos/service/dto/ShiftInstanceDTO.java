package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ShiftInstance} entity.
 */
@Schema(description = "Materialized per date. nextQueueNumber drives atomic number assignment (FR-48).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShiftInstanceDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate date;

    @NotNull
    @Size(max = 5)
    private String startTime;

    @NotNull
    @Size(max = 5)
    private String endTime;

    @NotNull
    @Min(value = 0)
    private Integer capacity;

    @NotNull
    private ShiftStatus status;

    @NotNull
    @Min(value = 1)
    private Integer nextQueueNumber;

    @NotNull
    private ClinicDTO clinic;

    private ShiftTemplateDTO template;

    @NotNull
    private ClinicMemberDTO doctorMember;

    private ClinicMemberDTO substituteMember;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public ShiftStatus getStatus() {
        return status;
    }

    public void setStatus(ShiftStatus status) {
        this.status = status;
    }

    public Integer getNextQueueNumber() {
        return nextQueueNumber;
    }

    public void setNextQueueNumber(Integer nextQueueNumber) {
        this.nextQueueNumber = nextQueueNumber;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public ShiftTemplateDTO getTemplate() {
        return template;
    }

    public void setTemplate(ShiftTemplateDTO template) {
        this.template = template;
    }

    public ClinicMemberDTO getDoctorMember() {
        return doctorMember;
    }

    public void setDoctorMember(ClinicMemberDTO doctorMember) {
        this.doctorMember = doctorMember;
    }

    public ClinicMemberDTO getSubstituteMember() {
        return substituteMember;
    }

    public void setSubstituteMember(ClinicMemberDTO substituteMember) {
        this.substituteMember = substituteMember;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShiftInstanceDTO)) {
            return false;
        }

        ShiftInstanceDTO shiftInstanceDTO = (ShiftInstanceDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shiftInstanceDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShiftInstanceDTO{" +
            "id=" + getId() +
            ", date='" + getDate() + "'" +
            ", startTime='" + getStartTime() + "'" +
            ", endTime='" + getEndTime() + "'" +
            ", capacity=" + getCapacity() +
            ", status='" + getStatus() + "'" +
            ", nextQueueNumber=" + getNextQueueNumber() +
            ", clinic=" + getClinic() +
            ", template=" + getTemplate() +
            ", doctorMember=" + getDoctorMember() +
            ", substituteMember=" + getSubstituteMember() +
            "}";
    }
}

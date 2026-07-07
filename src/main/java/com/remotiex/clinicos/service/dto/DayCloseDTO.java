package com.remotiex.clinicos.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.DayClose} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DayCloseDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate date;

    @NotNull
    private BigDecimal expectedCash;

    @NotNull
    private BigDecimal countedCash;

    @NotNull
    private BigDecimal discrepancy;

    @Size(max = 255)
    private String note;

    @NotNull
    private ClinicDTO clinic;

    private UserProfileDTO closedBy;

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

    public BigDecimal getExpectedCash() {
        return expectedCash;
    }

    public void setExpectedCash(BigDecimal expectedCash) {
        this.expectedCash = expectedCash;
    }

    public BigDecimal getCountedCash() {
        return countedCash;
    }

    public void setCountedCash(BigDecimal countedCash) {
        this.countedCash = countedCash;
    }

    public BigDecimal getDiscrepancy() {
        return discrepancy;
    }

    public void setDiscrepancy(BigDecimal discrepancy) {
        this.discrepancy = discrepancy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public UserProfileDTO getClosedBy() {
        return closedBy;
    }

    public void setClosedBy(UserProfileDTO closedBy) {
        this.closedBy = closedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DayCloseDTO)) {
            return false;
        }

        DayCloseDTO dayCloseDTO = (DayCloseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, dayCloseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DayCloseDTO{" +
            "id=" + getId() +
            ", date='" + getDate() + "'" +
            ", expectedCash=" + getExpectedCash() +
            ", countedCash=" + getCountedCash() +
            ", discrepancy=" + getDiscrepancy() +
            ", note='" + getNote() + "'" +
            ", clinic=" + getClinic() +
            ", closedBy=" + getClosedBy() +
            "}";
    }
}

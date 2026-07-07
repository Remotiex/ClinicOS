package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.BookingMode;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ShiftTemplate} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShiftTemplateDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 0)
    @Max(value = 6)
    private Integer weekday;

    @NotNull
    @Size(max = 5)
    private String startTime;

    @NotNull
    @Size(max = 5)
    private String endTime;

    @NotNull
    @Min(value = 1)
    private Integer capacity;

    @NotNull
    private BookingMode bookingMode;

    @NotNull
    private Boolean active;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private ClinicMemberDTO doctorMember;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWeekday() {
        return weekday;
    }

    public void setWeekday(Integer weekday) {
        this.weekday = weekday;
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

    public BookingMode getBookingMode() {
        return bookingMode;
    }

    public void setBookingMode(BookingMode bookingMode) {
        this.bookingMode = bookingMode;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShiftTemplateDTO)) {
            return false;
        }

        ShiftTemplateDTO shiftTemplateDTO = (ShiftTemplateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shiftTemplateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShiftTemplateDTO{" +
            "id=" + getId() +
            ", weekday=" + getWeekday() +
            ", startTime='" + getStartTime() + "'" +
            ", endTime='" + getEndTime() + "'" +
            ", capacity=" + getCapacity() +
            ", bookingMode='" + getBookingMode() + "'" +
            ", active='" + getActive() + "'" +
            ", clinic=" + getClinic() +
            ", doctorMember=" + getDoctorMember() +
            "}";
    }
}

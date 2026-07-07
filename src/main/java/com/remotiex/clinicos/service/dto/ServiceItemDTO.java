package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ServiceItem} entity.
 */
@Schema(description = "Catalog item: كشف / استشارة / إجراء / فتح ملف. doctorMember null = clinic-level.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ServiceItemDTO implements Serializable {

    private Long id;

    @NotNull
    private ServiceKind kind;

    @NotNull
    @Size(max = 120)
    private String nameAr;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal price;

    @Min(value = 0)
    private Integer followupWindowDays;

    @DecimalMin(value = "0")
    private BigDecimal followupPrice;

    @NotNull
    private Boolean active;

    @NotNull
    private ClinicDTO clinic;

    private ClinicMemberDTO doctorMember;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ServiceKind getKind() {
        return kind;
    }

    public void setKind(ServiceKind kind) {
        this.kind = kind;
    }

    public String getNameAr() {
        return nameAr;
    }

    public void setNameAr(String nameAr) {
        this.nameAr = nameAr;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getFollowupWindowDays() {
        return followupWindowDays;
    }

    public void setFollowupWindowDays(Integer followupWindowDays) {
        this.followupWindowDays = followupWindowDays;
    }

    public BigDecimal getFollowupPrice() {
        return followupPrice;
    }

    public void setFollowupPrice(BigDecimal followupPrice) {
        this.followupPrice = followupPrice;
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
        if (!(o instanceof ServiceItemDTO)) {
            return false;
        }

        ServiceItemDTO serviceItemDTO = (ServiceItemDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, serviceItemDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ServiceItemDTO{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", nameAr='" + getNameAr() + "'" +
            ", price=" + getPrice() +
            ", followupWindowDays=" + getFollowupWindowDays() +
            ", followupPrice=" + getFollowupPrice() +
            ", active='" + getActive() + "'" +
            ", clinic=" + getClinic() +
            ", doctorMember=" + getDoctorMember() +
            "}";
    }
}

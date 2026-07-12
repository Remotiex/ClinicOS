package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Create/update a price-list item. {@code doctorMemberId} null = clinic-level (e.g. file fee). */
public class ServiceItemVM {

    @NotNull
    private ServiceKind kind;

    @NotBlank
    @Size(max = 120)
    private String nameAr;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;

    @Min(0)
    private Integer followupWindowDays;

    @DecimalMin("0.0")
    private BigDecimal followupPrice;

    private Boolean active;

    private Long doctorMemberId;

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

    public Long getDoctorMemberId() {
        return doctorMemberId;
    }

    public void setDoctorMemberId(Long doctorMemberId) {
        this.doctorMemberId = doctorMemberId;
    }
}

package com.remotiex.clinicos.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.BookingLine} entity.
 */
@Schema(description = "A line on a visit (FR-44 mid-visit additions). Price frozen at add time.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingLineDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal priceAtTime;

    @DecimalMin(value = "0")
    private BigDecimal discount;

    @Size(max = 255)
    private String discountReason;

    private UUID clientId;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private BookingDTO booking;

    @NotNull
    private ServiceItemDTO serviceItem;

    private UserProfileDTO addedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPriceAtTime() {
        return priceAtTime;
    }

    public void setPriceAtTime(BigDecimal priceAtTime) {
        this.priceAtTime = priceAtTime;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public String getDiscountReason() {
        return discountReason;
    }

    public void setDiscountReason(String discountReason) {
        this.discountReason = discountReason;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public BookingDTO getBooking() {
        return booking;
    }

    public void setBooking(BookingDTO booking) {
        this.booking = booking;
    }

    public ServiceItemDTO getServiceItem() {
        return serviceItem;
    }

    public void setServiceItem(ServiceItemDTO serviceItem) {
        this.serviceItem = serviceItem;
    }

    public UserProfileDTO getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(UserProfileDTO addedBy) {
        this.addedBy = addedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookingLineDTO)) {
            return false;
        }

        BookingLineDTO bookingLineDTO = (BookingLineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, bookingLineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingLineDTO{" +
            "id=" + getId() +
            ", priceAtTime=" + getPriceAtTime() +
            ", discount=" + getDiscount() +
            ", discountReason='" + getDiscountReason() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            ", serviceItem=" + getServiceItem() +
            ", addedBy=" + getAddedBy() +
            "}";
    }
}

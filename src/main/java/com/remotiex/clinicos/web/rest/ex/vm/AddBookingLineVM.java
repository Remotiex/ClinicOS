package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

/** FR-44: add a service to an open visit (كشف + injection decided in the room). Price is frozen now. */
public class AddBookingLineVM {

    @NotNull
    private Long serviceItemId;

    @DecimalMin("0.0")
    private BigDecimal discount;

    @Size(max = 255)
    private String discountReason;

    private UUID clientId;

    public Long getServiceItemId() {
        return serviceItemId;
    }

    public void setServiceItemId(Long serviceItemId) {
        this.serviceItemId = serviceItemId;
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
}

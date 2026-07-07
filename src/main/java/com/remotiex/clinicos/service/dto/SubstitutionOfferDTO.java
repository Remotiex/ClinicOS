package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.SubstitutionResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.SubstitutionOffer} entity.
 */
@Schema(description = "FR-43: booking stays CONFIRMED while the patient decides stay/cancel.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SubstitutionOfferDTO implements Serializable {

    private Long id;

    private BigDecimal priceDelta;

    @NotNull
    private SubstitutionResponse response;

    private Instant respondedAt;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private BookingDTO booking;

    @NotNull
    private ShiftInstanceDTO shiftInstance;

    @NotNull
    private ClinicMemberDTO substituteMember;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }

    public void setPriceDelta(BigDecimal priceDelta) {
        this.priceDelta = priceDelta;
    }

    public SubstitutionResponse getResponse() {
        return response;
    }

    public void setResponse(SubstitutionResponse response) {
        this.response = response;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Instant respondedAt) {
        this.respondedAt = respondedAt;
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

    public ShiftInstanceDTO getShiftInstance() {
        return shiftInstance;
    }

    public void setShiftInstance(ShiftInstanceDTO shiftInstance) {
        this.shiftInstance = shiftInstance;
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
        if (!(o instanceof SubstitutionOfferDTO)) {
            return false;
        }

        SubstitutionOfferDTO substitutionOfferDTO = (SubstitutionOfferDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, substitutionOfferDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SubstitutionOfferDTO{" +
            "id=" + getId() +
            ", priceDelta=" + getPriceDelta() +
            ", response='" + getResponse() + "'" +
            ", respondedAt='" + getRespondedAt() + "'" +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            ", shiftInstance=" + getShiftInstance() +
            ", substituteMember=" + getSubstituteMember() +
            "}";
    }
}

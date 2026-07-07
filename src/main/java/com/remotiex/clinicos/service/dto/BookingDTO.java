package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.Booking} entity.
 */
@Schema(description = "Booking = visit: one row through the whole state machine.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingDTO implements Serializable {

    private Long id;

    @NotNull
    private BookingState state;

    private Integer queueNumber;

    private Integer queuePosition;

    @NotNull
    private BookingSource source;

    @NotNull
    private Boolean isOverbook;

    private Boolean isSkipped;

    @Size(max = 255)
    private String cancellationReason;

    private Instant expiresAt;

    private UUID clientId;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private ShiftInstanceDTO shiftInstance;

    @NotNull
    private PatientProfileDTO profile;

    @NotNull
    private PatientAccountDTO account;

    private ServiceItemDTO visitTypeService;

    private BookingDTO parentBooking;

    private ClinicPolicyDTO policyVersion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BookingState getState() {
        return state;
    }

    public void setState(BookingState state) {
        this.state = state;
    }

    public Integer getQueueNumber() {
        return queueNumber;
    }

    public void setQueueNumber(Integer queueNumber) {
        this.queueNumber = queueNumber;
    }

    public Integer getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }

    public BookingSource getSource() {
        return source;
    }

    public void setSource(BookingSource source) {
        this.source = source;
    }

    public Boolean getIsOverbook() {
        return isOverbook;
    }

    public void setIsOverbook(Boolean isOverbook) {
        this.isOverbook = isOverbook;
    }

    public Boolean getIsSkipped() {
        return isSkipped;
    }

    public void setIsSkipped(Boolean isSkipped) {
        this.isSkipped = isSkipped;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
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

    public ShiftInstanceDTO getShiftInstance() {
        return shiftInstance;
    }

    public void setShiftInstance(ShiftInstanceDTO shiftInstance) {
        this.shiftInstance = shiftInstance;
    }

    public PatientProfileDTO getProfile() {
        return profile;
    }

    public void setProfile(PatientProfileDTO profile) {
        this.profile = profile;
    }

    public PatientAccountDTO getAccount() {
        return account;
    }

    public void setAccount(PatientAccountDTO account) {
        this.account = account;
    }

    public ServiceItemDTO getVisitTypeService() {
        return visitTypeService;
    }

    public void setVisitTypeService(ServiceItemDTO visitTypeService) {
        this.visitTypeService = visitTypeService;
    }

    public BookingDTO getParentBooking() {
        return parentBooking;
    }

    public void setParentBooking(BookingDTO parentBooking) {
        this.parentBooking = parentBooking;
    }

    public ClinicPolicyDTO getPolicyVersion() {
        return policyVersion;
    }

    public void setPolicyVersion(ClinicPolicyDTO policyVersion) {
        this.policyVersion = policyVersion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookingDTO)) {
            return false;
        }

        BookingDTO bookingDTO = (BookingDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, bookingDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingDTO{" +
            "id=" + getId() +
            ", state='" + getState() + "'" +
            ", queueNumber=" + getQueueNumber() +
            ", queuePosition=" + getQueuePosition() +
            ", source='" + getSource() + "'" +
            ", isOverbook='" + getIsOverbook() + "'" +
            ", isSkipped='" + getIsSkipped() + "'" +
            ", cancellationReason='" + getCancellationReason() + "'" +
            ", expiresAt='" + getExpiresAt() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", clinic=" + getClinic() +
            ", shiftInstance=" + getShiftInstance() +
            ", profile=" + getProfile() +
            ", account=" + getAccount() +
            ", visitTypeService=" + getVisitTypeService() +
            ", parentBooking=" + getParentBooking() +
            ", policyVersion=" + getPolicyVersion() +
            "}";
    }
}

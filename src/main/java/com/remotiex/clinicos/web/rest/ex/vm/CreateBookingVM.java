package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.BookingSource;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Book a patient into a dated shift. The queue number is assigned atomically by the server. */
public class CreateBookingVM {

    @NotNull
    private Long shiftInstanceId;

    @NotNull
    private Long profileId;

    /** The visit type (كشف / استشارة / procedure) from the price list. Optional at booking time. */
    private Long visitTypeServiceId;

    /**
     * FR-04: for an استشارة (follow-up), the id of the original كشف booking it follows from. Drives the
     * follow-up window / discounted price. Must belong to the SAME patient profile.
     */
    private Long parentBookingId;

    /**
     * FR-03 SLOTS shifts only: the 1-based appointment slot the patient chose
     * (see {@code GET /shift-instances/{id}/slots}). REQUIRED for a slotted shift, and rejected for a
     * number-based one. For NUMBER shifts the server assigns the نمرة itself — never send one.
     */
    private Integer slotIndex;

    /** Defaults to RECEPTIONIST. */
    private BookingSource source;

    /** FR-08 overbook / emergency insert: bypasses capacity. Logged. */
    private Boolean isOverbook;

    /** FR-09: set true to book anyway after the duplicate warning. */
    private Boolean allowDuplicate;

    /** Offline idempotency key (generated on the device). */
    private UUID clientId;

    public Long getShiftInstanceId() {
        return shiftInstanceId;
    }

    public void setShiftInstanceId(Long shiftInstanceId) {
        this.shiftInstanceId = shiftInstanceId;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public Long getVisitTypeServiceId() {
        return visitTypeServiceId;
    }

    public void setVisitTypeServiceId(Long visitTypeServiceId) {
        this.visitTypeServiceId = visitTypeServiceId;
    }

    public Long getParentBookingId() {
        return parentBookingId;
    }

    public void setParentBookingId(Long parentBookingId) {
        this.parentBookingId = parentBookingId;
    }

    public Integer getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(Integer slotIndex) {
        this.slotIndex = slotIndex;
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

    public Boolean getAllowDuplicate() {
        return allowDuplicate;
    }

    public void setAllowDuplicate(Boolean allowDuplicate) {
        this.allowDuplicate = allowDuplicate;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }
}

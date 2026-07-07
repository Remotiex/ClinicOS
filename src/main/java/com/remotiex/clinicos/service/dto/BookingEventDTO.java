package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.BookingEvent} entity.
 */
@Schema(description = "Append-only transition log — the booking audit trail.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingEventDTO implements Serializable {

    private Long id;

    private BookingState fromState;

    @NotNull
    private BookingState toState;

    @NotNull
    private ActorKind actorKind;

    @Size(max = 255)
    private String reason;

    @Lob
    private String meta;

    @NotNull
    private Instant at;

    @NotNull
    private ClinicDTO clinic;

    @NotNull
    private BookingDTO booking;

    private UserProfileDTO actorUser;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BookingState getFromState() {
        return fromState;
    }

    public void setFromState(BookingState fromState) {
        this.fromState = fromState;
    }

    public BookingState getToState() {
        return toState;
    }

    public void setToState(BookingState toState) {
        this.toState = toState;
    }

    public ActorKind getActorKind() {
        return actorKind;
    }

    public void setActorKind(ActorKind actorKind) {
        this.actorKind = actorKind;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getMeta() {
        return meta;
    }

    public void setMeta(String meta) {
        this.meta = meta;
    }

    public Instant getAt() {
        return at;
    }

    public void setAt(Instant at) {
        this.at = at;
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

    public UserProfileDTO getActorUser() {
        return actorUser;
    }

    public void setActorUser(UserProfileDTO actorUser) {
        this.actorUser = actorUser;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookingEventDTO)) {
            return false;
        }

        BookingEventDTO bookingEventDTO = (BookingEventDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, bookingEventDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingEventDTO{" +
            "id=" + getId() +
            ", fromState='" + getFromState() + "'" +
            ", toState='" + getToState() + "'" +
            ", actorKind='" + getActorKind() + "'" +
            ", reason='" + getReason() + "'" +
            ", meta='" + getMeta() + "'" +
            ", at='" + getAt() + "'" +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            ", actorUser=" + getActorUser() +
            "}";
    }
}

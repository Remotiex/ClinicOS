package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Append-only transition log — the booking audit trail.
 */
@Entity
@Table(name = "booking_event")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "bookingevent")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_state")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private BookingState fromState;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "to_state", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private BookingState toState;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "actor_kind", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ActorKind actorKind;

    @Size(max = 255)
    @Column(name = "reason", length = 255)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String reason;

    @Lob
    @Column(name = "meta")
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String meta;

    @NotNull
    @Column(name = "at", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant at;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile actorUser;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public BookingEvent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BookingState getFromState() {
        return this.fromState;
    }

    public BookingEvent fromState(BookingState fromState) {
        this.setFromState(fromState);
        return this;
    }

    public void setFromState(BookingState fromState) {
        this.fromState = fromState;
    }

    public BookingState getToState() {
        return this.toState;
    }

    public BookingEvent toState(BookingState toState) {
        this.setToState(toState);
        return this;
    }

    public void setToState(BookingState toState) {
        this.toState = toState;
    }

    public ActorKind getActorKind() {
        return this.actorKind;
    }

    public BookingEvent actorKind(ActorKind actorKind) {
        this.setActorKind(actorKind);
        return this;
    }

    public void setActorKind(ActorKind actorKind) {
        this.actorKind = actorKind;
    }

    public String getReason() {
        return this.reason;
    }

    public BookingEvent reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getMeta() {
        return this.meta;
    }

    public BookingEvent meta(String meta) {
        this.setMeta(meta);
        return this;
    }

    public void setMeta(String meta) {
        this.meta = meta;
    }

    public Instant getAt() {
        return this.at;
    }

    public BookingEvent at(Instant at) {
        this.setAt(at);
        return this;
    }

    public void setAt(Instant at) {
        this.at = at;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public BookingEvent clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public BookingEvent booking(Booking booking) {
        this.setBooking(booking);
        return this;
    }

    public UserProfile getActorUser() {
        return this.actorUser;
    }

    public void setActorUser(UserProfile userProfile) {
        this.actorUser = userProfile;
    }

    public BookingEvent actorUser(UserProfile userProfile) {
        this.setActorUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookingEvent)) {
            return false;
        }
        return getId() != null && getId().equals(((BookingEvent) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingEvent{" +
            "id=" + getId() +
            ", fromState='" + getFromState() + "'" +
            ", toState='" + getToState() + "'" +
            ", actorKind='" + getActorKind() + "'" +
            ", reason='" + getReason() + "'" +
            ", meta='" + getMeta() + "'" +
            ", at='" + getAt() + "'" +
            "}";
    }
}

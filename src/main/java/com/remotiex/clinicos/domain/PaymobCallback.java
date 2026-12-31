package com.remotiex.clinicos.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A callback with a valid signature, stored before it is acted on.
 */
@Schema(description = "A callback with a valid signature, stored before it is acted on.")
@Entity
@Table(name = "paymob_callback")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PaymobCallback implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Transaction and outcome, so that a repeat is recognised but a later outcome is not.
     */
    @Schema(description = "Transaction and outcome, so that a repeat is recognised but a later outcome is not.", required = true)
    @NotNull
    @Size(max = 80)
    @Column(name = "event_key", length = 80, nullable = false, unique = true)
    private String eventKey;

    /**
     * Without the card token, which is stored encrypted.
     */
    @Schema(description = "Without the card token, which is stored encrypted.", required = true)
    @Lob
    @Column(name = "payload", nullable = false)
    private String payload;

    @NotNull
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Size(max = 255)
    @Column(name = "error", length = 255)
    private String error;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PaymobCallback id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventKey() {
        return this.eventKey;
    }

    public PaymobCallback eventKey(String eventKey) {
        this.setEventKey(eventKey);
        return this;
    }

    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }

    public String getPayload() {
        return this.payload;
    }

    public PaymobCallback payload(String payload) {
        this.setPayload(payload);
        return this;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public Instant getReceivedAt() {
        return this.receivedAt;
    }

    public PaymobCallback receivedAt(Instant receivedAt) {
        this.setReceivedAt(receivedAt);
        return this;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Instant getProcessedAt() {
        return this.processedAt;
    }

    public PaymobCallback processedAt(Instant processedAt) {
        this.setProcessedAt(processedAt);
        return this;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }

    public String getError() {
        return this.error;
    }

    public PaymobCallback error(String error) {
        this.setError(error);
        return this;
    }

    public void setError(String error) {
        this.error = error;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymobCallback)) {
            return false;
        }
        return getId() != null && getId().equals(((PaymobCallback) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PaymobCallback{" +
            "id=" + getId() +
            ", eventKey='" + getEventKey() + "'" +
            ", payload='" + getPayload() + "'" +
            ", receivedAt='" + getReceivedAt() + "'" +
            ", processedAt='" + getProcessedAt() + "'" +
            ", error='" + getError() + "'" +
            "}";
    }
}

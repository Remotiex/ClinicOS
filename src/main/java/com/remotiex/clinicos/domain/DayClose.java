package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A DayClose.
 */
@Entity
@Table(name = "day_close")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "dayclose")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DayClose implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Column(name = "date", nullable = false)
    private LocalDate date;

    @NotNull
    @Column(name = "expected_cash", precision = 21, scale = 2, nullable = false)
    private BigDecimal expectedCash;

    @NotNull
    @Column(name = "counted_cash", precision = 21, scale = 2, nullable = false)
    private BigDecimal countedCash;

    @NotNull
    @Column(name = "discrepancy", precision = 21, scale = 2, nullable = false)
    private BigDecimal discrepancy;

    @Size(max = 255)
    @Column(name = "note", length = 255)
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
    private String note;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile closedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DayClose id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public DayClose date(LocalDate date) {
        this.setDate(date);
        return this;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getExpectedCash() {
        return this.expectedCash;
    }

    public DayClose expectedCash(BigDecimal expectedCash) {
        this.setExpectedCash(expectedCash);
        return this;
    }

    public void setExpectedCash(BigDecimal expectedCash) {
        this.expectedCash = expectedCash;
    }

    public BigDecimal getCountedCash() {
        return this.countedCash;
    }

    public DayClose countedCash(BigDecimal countedCash) {
        this.setCountedCash(countedCash);
        return this;
    }

    public void setCountedCash(BigDecimal countedCash) {
        this.countedCash = countedCash;
    }

    public BigDecimal getDiscrepancy() {
        return this.discrepancy;
    }

    public DayClose discrepancy(BigDecimal discrepancy) {
        this.setDiscrepancy(discrepancy);
        return this;
    }

    public void setDiscrepancy(BigDecimal discrepancy) {
        this.discrepancy = discrepancy;
    }

    public String getNote() {
        return this.note;
    }

    public DayClose note(String note) {
        this.setNote(note);
        return this;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public DayClose clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public UserProfile getClosedBy() {
        return this.closedBy;
    }

    public void setClosedBy(UserProfile userProfile) {
        this.closedBy = userProfile;
    }

    public DayClose closedBy(UserProfile userProfile) {
        this.setClosedBy(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DayClose)) {
            return false;
        }
        return getId() != null && getId().equals(((DayClose) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DayClose{" +
            "id=" + getId() +
            ", date='" + getDate() + "'" +
            ", expectedCash=" + getExpectedCash() +
            ", countedCash=" + getCountedCash() +
            ", discrepancy=" + getDiscrepancy() +
            ", note='" + getNote() + "'" +
            "}";
    }
}

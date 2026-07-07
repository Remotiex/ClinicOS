package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Materialized per date. nextQueueNumber drives atomic number assignment (FR-48).
 */
@Entity
@Table(name = "shift_instance")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "shiftinstance")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShiftInstance implements Serializable {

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
    @Size(max = 5)
    @Column(name = "start_time", length = 5, nullable = false)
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
    private String startTime;

    @NotNull
    @Size(max = 5)
    @Column(name = "end_time", length = 5, nullable = false)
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
    private String endTime;

    @NotNull
    @Min(value = 0)
    @Column(name = "capacity", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer capacity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private ShiftStatus status;

    @NotNull
    @Min(value = 1)
    @Column(name = "next_queue_number", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer nextQueueNumber;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "doctorMember" }, allowSetters = true)
    private ShiftTemplate template;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember doctorMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "clinic", "userProfile" }, allowSetters = true)
    private ClinicMember substituteMember;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ShiftInstance id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public ShiftInstance date(LocalDate date) {
        this.setDate(date);
        return this;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStartTime() {
        return this.startTime;
    }

    public ShiftInstance startTime(String startTime) {
        this.setStartTime(startTime);
        return this;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public ShiftInstance endTime(String endTime) {
        this.setEndTime(endTime);
        return this;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getCapacity() {
        return this.capacity;
    }

    public ShiftInstance capacity(Integer capacity) {
        this.setCapacity(capacity);
        return this;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public ShiftStatus getStatus() {
        return this.status;
    }

    public ShiftInstance status(ShiftStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ShiftStatus status) {
        this.status = status;
    }

    public Integer getNextQueueNumber() {
        return this.nextQueueNumber;
    }

    public ShiftInstance nextQueueNumber(Integer nextQueueNumber) {
        this.setNextQueueNumber(nextQueueNumber);
        return this;
    }

    public void setNextQueueNumber(Integer nextQueueNumber) {
        this.nextQueueNumber = nextQueueNumber;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public ShiftInstance clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public ShiftTemplate getTemplate() {
        return this.template;
    }

    public void setTemplate(ShiftTemplate shiftTemplate) {
        this.template = shiftTemplate;
    }

    public ShiftInstance template(ShiftTemplate shiftTemplate) {
        this.setTemplate(shiftTemplate);
        return this;
    }

    public ClinicMember getDoctorMember() {
        return this.doctorMember;
    }

    public void setDoctorMember(ClinicMember clinicMember) {
        this.doctorMember = clinicMember;
    }

    public ShiftInstance doctorMember(ClinicMember clinicMember) {
        this.setDoctorMember(clinicMember);
        return this;
    }

    public ClinicMember getSubstituteMember() {
        return this.substituteMember;
    }

    public void setSubstituteMember(ClinicMember clinicMember) {
        this.substituteMember = clinicMember;
    }

    public ShiftInstance substituteMember(ClinicMember clinicMember) {
        this.setSubstituteMember(clinicMember);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShiftInstance)) {
            return false;
        }
        return getId() != null && getId().equals(((ShiftInstance) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShiftInstance{" +
            "id=" + getId() +
            ", date='" + getDate() + "'" +
            ", startTime='" + getStartTime() + "'" +
            ", endTime='" + getEndTime() + "'" +
            ", capacity=" + getCapacity() +
            ", status='" + getStatus() + "'" +
            ", nextQueueNumber=" + getNextQueueNumber() +
            "}";
    }
}

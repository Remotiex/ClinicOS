package com.remotiex.clinicos.service.criteria;

import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.ShiftInstance} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.ShiftInstanceResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /shift-instances?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShiftInstanceCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ShiftStatus
     */
    public static class ShiftStatusFilter extends Filter<ShiftStatus> {

        public ShiftStatusFilter() {}

        public ShiftStatusFilter(ShiftStatusFilter filter) {
            super(filter);
        }

        @Override
        public ShiftStatusFilter copy() {
            return new ShiftStatusFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter date;

    private StringFilter startTime;

    private StringFilter endTime;

    private IntegerFilter capacity;

    private ShiftStatusFilter status;

    private IntegerFilter nextQueueNumber;

    private LongFilter clinicId;

    private LongFilter templateId;

    private LongFilter doctorMemberId;

    private LongFilter substituteMemberId;

    private Boolean distinct;

    public ShiftInstanceCriteria() {}

    public ShiftInstanceCriteria(ShiftInstanceCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.date = other.optionalDate().map(LocalDateFilter::copy).orElse(null);
        this.startTime = other.optionalStartTime().map(StringFilter::copy).orElse(null);
        this.endTime = other.optionalEndTime().map(StringFilter::copy).orElse(null);
        this.capacity = other.optionalCapacity().map(IntegerFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(ShiftStatusFilter::copy).orElse(null);
        this.nextQueueNumber = other.optionalNextQueueNumber().map(IntegerFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.templateId = other.optionalTemplateId().map(LongFilter::copy).orElse(null);
        this.doctorMemberId = other.optionalDoctorMemberId().map(LongFilter::copy).orElse(null);
        this.substituteMemberId = other.optionalSubstituteMemberId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ShiftInstanceCriteria copy() {
        return new ShiftInstanceCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public LocalDateFilter getDate() {
        return date;
    }

    public Optional<LocalDateFilter> optionalDate() {
        return Optional.ofNullable(date);
    }

    public LocalDateFilter date() {
        if (date == null) {
            setDate(new LocalDateFilter());
        }
        return date;
    }

    public void setDate(LocalDateFilter date) {
        this.date = date;
    }

    public StringFilter getStartTime() {
        return startTime;
    }

    public Optional<StringFilter> optionalStartTime() {
        return Optional.ofNullable(startTime);
    }

    public StringFilter startTime() {
        if (startTime == null) {
            setStartTime(new StringFilter());
        }
        return startTime;
    }

    public void setStartTime(StringFilter startTime) {
        this.startTime = startTime;
    }

    public StringFilter getEndTime() {
        return endTime;
    }

    public Optional<StringFilter> optionalEndTime() {
        return Optional.ofNullable(endTime);
    }

    public StringFilter endTime() {
        if (endTime == null) {
            setEndTime(new StringFilter());
        }
        return endTime;
    }

    public void setEndTime(StringFilter endTime) {
        this.endTime = endTime;
    }

    public IntegerFilter getCapacity() {
        return capacity;
    }

    public Optional<IntegerFilter> optionalCapacity() {
        return Optional.ofNullable(capacity);
    }

    public IntegerFilter capacity() {
        if (capacity == null) {
            setCapacity(new IntegerFilter());
        }
        return capacity;
    }

    public void setCapacity(IntegerFilter capacity) {
        this.capacity = capacity;
    }

    public ShiftStatusFilter getStatus() {
        return status;
    }

    public Optional<ShiftStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public ShiftStatusFilter status() {
        if (status == null) {
            setStatus(new ShiftStatusFilter());
        }
        return status;
    }

    public void setStatus(ShiftStatusFilter status) {
        this.status = status;
    }

    public IntegerFilter getNextQueueNumber() {
        return nextQueueNumber;
    }

    public Optional<IntegerFilter> optionalNextQueueNumber() {
        return Optional.ofNullable(nextQueueNumber);
    }

    public IntegerFilter nextQueueNumber() {
        if (nextQueueNumber == null) {
            setNextQueueNumber(new IntegerFilter());
        }
        return nextQueueNumber;
    }

    public void setNextQueueNumber(IntegerFilter nextQueueNumber) {
        this.nextQueueNumber = nextQueueNumber;
    }

    public LongFilter getClinicId() {
        return clinicId;
    }

    public Optional<LongFilter> optionalClinicId() {
        return Optional.ofNullable(clinicId);
    }

    public LongFilter clinicId() {
        if (clinicId == null) {
            setClinicId(new LongFilter());
        }
        return clinicId;
    }

    public void setClinicId(LongFilter clinicId) {
        this.clinicId = clinicId;
    }

    public LongFilter getTemplateId() {
        return templateId;
    }

    public Optional<LongFilter> optionalTemplateId() {
        return Optional.ofNullable(templateId);
    }

    public LongFilter templateId() {
        if (templateId == null) {
            setTemplateId(new LongFilter());
        }
        return templateId;
    }

    public void setTemplateId(LongFilter templateId) {
        this.templateId = templateId;
    }

    public LongFilter getDoctorMemberId() {
        return doctorMemberId;
    }

    public Optional<LongFilter> optionalDoctorMemberId() {
        return Optional.ofNullable(doctorMemberId);
    }

    public LongFilter doctorMemberId() {
        if (doctorMemberId == null) {
            setDoctorMemberId(new LongFilter());
        }
        return doctorMemberId;
    }

    public void setDoctorMemberId(LongFilter doctorMemberId) {
        this.doctorMemberId = doctorMemberId;
    }

    public LongFilter getSubstituteMemberId() {
        return substituteMemberId;
    }

    public Optional<LongFilter> optionalSubstituteMemberId() {
        return Optional.ofNullable(substituteMemberId);
    }

    public LongFilter substituteMemberId() {
        if (substituteMemberId == null) {
            setSubstituteMemberId(new LongFilter());
        }
        return substituteMemberId;
    }

    public void setSubstituteMemberId(LongFilter substituteMemberId) {
        this.substituteMemberId = substituteMemberId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ShiftInstanceCriteria that = (ShiftInstanceCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(date, that.date) &&
            Objects.equals(startTime, that.startTime) &&
            Objects.equals(endTime, that.endTime) &&
            Objects.equals(capacity, that.capacity) &&
            Objects.equals(status, that.status) &&
            Objects.equals(nextQueueNumber, that.nextQueueNumber) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(templateId, that.templateId) &&
            Objects.equals(doctorMemberId, that.doctorMemberId) &&
            Objects.equals(substituteMemberId, that.substituteMemberId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            date,
            startTime,
            endTime,
            capacity,
            status,
            nextQueueNumber,
            clinicId,
            templateId,
            doctorMemberId,
            substituteMemberId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShiftInstanceCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalDate().map(f -> "date=" + f + ", ").orElse("") +
            optionalStartTime().map(f -> "startTime=" + f + ", ").orElse("") +
            optionalEndTime().map(f -> "endTime=" + f + ", ").orElse("") +
            optionalCapacity().map(f -> "capacity=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalNextQueueNumber().map(f -> "nextQueueNumber=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalTemplateId().map(f -> "templateId=" + f + ", ").orElse("") +
            optionalDoctorMemberId().map(f -> "doctorMemberId=" + f + ", ").orElse("") +
            optionalSubstituteMemberId().map(f -> "substituteMemberId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

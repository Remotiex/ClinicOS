package com.remotiex.clinicos.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.PatientAccount} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.PatientAccountResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /patient-accounts?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PatientAccountCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter phone;

    private BooleanFilter isBlocked;

    private StringFilter blockReason;

    private LongFilter clinicId;

    private Boolean distinct;

    public PatientAccountCriteria() {}

    public PatientAccountCriteria(PatientAccountCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.phone = other.optionalPhone().map(StringFilter::copy).orElse(null);
        this.isBlocked = other.optionalIsBlocked().map(BooleanFilter::copy).orElse(null);
        this.blockReason = other.optionalBlockReason().map(StringFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public PatientAccountCriteria copy() {
        return new PatientAccountCriteria(this);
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

    public StringFilter getPhone() {
        return phone;
    }

    public Optional<StringFilter> optionalPhone() {
        return Optional.ofNullable(phone);
    }

    public StringFilter phone() {
        if (phone == null) {
            setPhone(new StringFilter());
        }
        return phone;
    }

    public void setPhone(StringFilter phone) {
        this.phone = phone;
    }

    public BooleanFilter getIsBlocked() {
        return isBlocked;
    }

    public Optional<BooleanFilter> optionalIsBlocked() {
        return Optional.ofNullable(isBlocked);
    }

    public BooleanFilter isBlocked() {
        if (isBlocked == null) {
            setIsBlocked(new BooleanFilter());
        }
        return isBlocked;
    }

    public void setIsBlocked(BooleanFilter isBlocked) {
        this.isBlocked = isBlocked;
    }

    public StringFilter getBlockReason() {
        return blockReason;
    }

    public Optional<StringFilter> optionalBlockReason() {
        return Optional.ofNullable(blockReason);
    }

    public StringFilter blockReason() {
        if (blockReason == null) {
            setBlockReason(new StringFilter());
        }
        return blockReason;
    }

    public void setBlockReason(StringFilter blockReason) {
        this.blockReason = blockReason;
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
        final PatientAccountCriteria that = (PatientAccountCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(phone, that.phone) &&
            Objects.equals(isBlocked, that.isBlocked) &&
            Objects.equals(blockReason, that.blockReason) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, phone, isBlocked, blockReason, clinicId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PatientAccountCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalPhone().map(f -> "phone=" + f + ", ").orElse("") +
            optionalIsBlocked().map(f -> "isBlocked=" + f + ", ").orElse("") +
            optionalBlockReason().map(f -> "blockReason=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

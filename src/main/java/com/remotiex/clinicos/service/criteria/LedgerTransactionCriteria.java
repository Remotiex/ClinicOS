package com.remotiex.clinicos.service.criteria;

import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.LedgerTransaction} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.LedgerTransactionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /ledger-transactions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LedgerTransactionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TransactionKind
     */
    public static class TransactionKindFilter extends Filter<TransactionKind> {

        public TransactionKindFilter() {}

        public TransactionKindFilter(TransactionKindFilter filter) {
            super(filter);
        }

        @Override
        public TransactionKindFilter copy() {
            return new TransactionKindFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private TransactionKindFilter kind;

    private StringFilter overrideReason;

    private InstantFilter at;

    private UUIDFilter clientId;

    private LongFilter clinicId;

    private LongFilter bookingId;

    private LongFilter shiftInstanceId;

    private LongFilter reversesTransactionId;

    private LongFilter createdById;

    private Boolean distinct;

    public LedgerTransactionCriteria() {}

    public LedgerTransactionCriteria(LedgerTransactionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.kind = other.optionalKind().map(TransactionKindFilter::copy).orElse(null);
        this.overrideReason = other.optionalOverrideReason().map(StringFilter::copy).orElse(null);
        this.at = other.optionalAt().map(InstantFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(UUIDFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.bookingId = other.optionalBookingId().map(LongFilter::copy).orElse(null);
        this.shiftInstanceId = other.optionalShiftInstanceId().map(LongFilter::copy).orElse(null);
        this.reversesTransactionId = other.optionalReversesTransactionId().map(LongFilter::copy).orElse(null);
        this.createdById = other.optionalCreatedById().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public LedgerTransactionCriteria copy() {
        return new LedgerTransactionCriteria(this);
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

    public TransactionKindFilter getKind() {
        return kind;
    }

    public Optional<TransactionKindFilter> optionalKind() {
        return Optional.ofNullable(kind);
    }

    public TransactionKindFilter kind() {
        if (kind == null) {
            setKind(new TransactionKindFilter());
        }
        return kind;
    }

    public void setKind(TransactionKindFilter kind) {
        this.kind = kind;
    }

    public StringFilter getOverrideReason() {
        return overrideReason;
    }

    public Optional<StringFilter> optionalOverrideReason() {
        return Optional.ofNullable(overrideReason);
    }

    public StringFilter overrideReason() {
        if (overrideReason == null) {
            setOverrideReason(new StringFilter());
        }
        return overrideReason;
    }

    public void setOverrideReason(StringFilter overrideReason) {
        this.overrideReason = overrideReason;
    }

    public InstantFilter getAt() {
        return at;
    }

    public Optional<InstantFilter> optionalAt() {
        return Optional.ofNullable(at);
    }

    public InstantFilter at() {
        if (at == null) {
            setAt(new InstantFilter());
        }
        return at;
    }

    public void setAt(InstantFilter at) {
        this.at = at;
    }

    public UUIDFilter getClientId() {
        return clientId;
    }

    public Optional<UUIDFilter> optionalClientId() {
        return Optional.ofNullable(clientId);
    }

    public UUIDFilter clientId() {
        if (clientId == null) {
            setClientId(new UUIDFilter());
        }
        return clientId;
    }

    public void setClientId(UUIDFilter clientId) {
        this.clientId = clientId;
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

    public LongFilter getBookingId() {
        return bookingId;
    }

    public Optional<LongFilter> optionalBookingId() {
        return Optional.ofNullable(bookingId);
    }

    public LongFilter bookingId() {
        if (bookingId == null) {
            setBookingId(new LongFilter());
        }
        return bookingId;
    }

    public void setBookingId(LongFilter bookingId) {
        this.bookingId = bookingId;
    }

    public LongFilter getShiftInstanceId() {
        return shiftInstanceId;
    }

    public Optional<LongFilter> optionalShiftInstanceId() {
        return Optional.ofNullable(shiftInstanceId);
    }

    public LongFilter shiftInstanceId() {
        if (shiftInstanceId == null) {
            setShiftInstanceId(new LongFilter());
        }
        return shiftInstanceId;
    }

    public void setShiftInstanceId(LongFilter shiftInstanceId) {
        this.shiftInstanceId = shiftInstanceId;
    }

    public LongFilter getReversesTransactionId() {
        return reversesTransactionId;
    }

    public Optional<LongFilter> optionalReversesTransactionId() {
        return Optional.ofNullable(reversesTransactionId);
    }

    public LongFilter reversesTransactionId() {
        if (reversesTransactionId == null) {
            setReversesTransactionId(new LongFilter());
        }
        return reversesTransactionId;
    }

    public void setReversesTransactionId(LongFilter reversesTransactionId) {
        this.reversesTransactionId = reversesTransactionId;
    }

    public LongFilter getCreatedById() {
        return createdById;
    }

    public Optional<LongFilter> optionalCreatedById() {
        return Optional.ofNullable(createdById);
    }

    public LongFilter createdById() {
        if (createdById == null) {
            setCreatedById(new LongFilter());
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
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
        final LedgerTransactionCriteria that = (LedgerTransactionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(kind, that.kind) &&
            Objects.equals(overrideReason, that.overrideReason) &&
            Objects.equals(at, that.at) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(bookingId, that.bookingId) &&
            Objects.equals(shiftInstanceId, that.shiftInstanceId) &&
            Objects.equals(reversesTransactionId, that.reversesTransactionId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            kind,
            overrideReason,
            at,
            clientId,
            clinicId,
            bookingId,
            shiftInstanceId,
            reversesTransactionId,
            createdById,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LedgerTransactionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalKind().map(f -> "kind=" + f + ", ").orElse("") +
            optionalOverrideReason().map(f -> "overrideReason=" + f + ", ").orElse("") +
            optionalAt().map(f -> "at=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalBookingId().map(f -> "bookingId=" + f + ", ").orElse("") +
            optionalShiftInstanceId().map(f -> "shiftInstanceId=" + f + ", ").orElse("") +
            optionalReversesTransactionId().map(f -> "reversesTransactionId=" + f + ", ").orElse("") +
            optionalCreatedById().map(f -> "createdById=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

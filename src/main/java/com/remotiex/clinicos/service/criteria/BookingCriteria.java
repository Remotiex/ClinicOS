package com.remotiex.clinicos.service.criteria;

import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.Booking} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.BookingResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /bookings?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingCriteria implements Serializable, Criteria {

    /**
     * Class for filtering BookingState
     */
    public static class BookingStateFilter extends Filter<BookingState> {

        public BookingStateFilter() {}

        public BookingStateFilter(BookingStateFilter filter) {
            super(filter);
        }

        @Override
        public BookingStateFilter copy() {
            return new BookingStateFilter(this);
        }
    }

    /**
     * Class for filtering BookingSource
     */
    public static class BookingSourceFilter extends Filter<BookingSource> {

        public BookingSourceFilter() {}

        public BookingSourceFilter(BookingSourceFilter filter) {
            super(filter);
        }

        @Override
        public BookingSourceFilter copy() {
            return new BookingSourceFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BookingStateFilter state;

    private IntegerFilter queueNumber;

    private IntegerFilter queuePosition;

    private BookingSourceFilter source;

    private BooleanFilter isOverbook;

    private BooleanFilter isSkipped;

    private StringFilter cancellationReason;

    private InstantFilter expiresAt;

    private UUIDFilter clientId;

    private LongFilter clinicId;

    private LongFilter shiftInstanceId;

    private LongFilter profileId;

    private LongFilter accountId;

    private LongFilter visitTypeServiceId;

    private LongFilter parentBookingId;

    private LongFilter policyVersionId;

    private Boolean distinct;

    public BookingCriteria() {}

    public BookingCriteria(BookingCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.state = other.optionalState().map(BookingStateFilter::copy).orElse(null);
        this.queueNumber = other.optionalQueueNumber().map(IntegerFilter::copy).orElse(null);
        this.queuePosition = other.optionalQueuePosition().map(IntegerFilter::copy).orElse(null);
        this.source = other.optionalSource().map(BookingSourceFilter::copy).orElse(null);
        this.isOverbook = other.optionalIsOverbook().map(BooleanFilter::copy).orElse(null);
        this.isSkipped = other.optionalIsSkipped().map(BooleanFilter::copy).orElse(null);
        this.cancellationReason = other.optionalCancellationReason().map(StringFilter::copy).orElse(null);
        this.expiresAt = other.optionalExpiresAt().map(InstantFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(UUIDFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.shiftInstanceId = other.optionalShiftInstanceId().map(LongFilter::copy).orElse(null);
        this.profileId = other.optionalProfileId().map(LongFilter::copy).orElse(null);
        this.accountId = other.optionalAccountId().map(LongFilter::copy).orElse(null);
        this.visitTypeServiceId = other.optionalVisitTypeServiceId().map(LongFilter::copy).orElse(null);
        this.parentBookingId = other.optionalParentBookingId().map(LongFilter::copy).orElse(null);
        this.policyVersionId = other.optionalPolicyVersionId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public BookingCriteria copy() {
        return new BookingCriteria(this);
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

    public BookingStateFilter getState() {
        return state;
    }

    public Optional<BookingStateFilter> optionalState() {
        return Optional.ofNullable(state);
    }

    public BookingStateFilter state() {
        if (state == null) {
            setState(new BookingStateFilter());
        }
        return state;
    }

    public void setState(BookingStateFilter state) {
        this.state = state;
    }

    public IntegerFilter getQueueNumber() {
        return queueNumber;
    }

    public Optional<IntegerFilter> optionalQueueNumber() {
        return Optional.ofNullable(queueNumber);
    }

    public IntegerFilter queueNumber() {
        if (queueNumber == null) {
            setQueueNumber(new IntegerFilter());
        }
        return queueNumber;
    }

    public void setQueueNumber(IntegerFilter queueNumber) {
        this.queueNumber = queueNumber;
    }

    public IntegerFilter getQueuePosition() {
        return queuePosition;
    }

    public Optional<IntegerFilter> optionalQueuePosition() {
        return Optional.ofNullable(queuePosition);
    }

    public IntegerFilter queuePosition() {
        if (queuePosition == null) {
            setQueuePosition(new IntegerFilter());
        }
        return queuePosition;
    }

    public void setQueuePosition(IntegerFilter queuePosition) {
        this.queuePosition = queuePosition;
    }

    public BookingSourceFilter getSource() {
        return source;
    }

    public Optional<BookingSourceFilter> optionalSource() {
        return Optional.ofNullable(source);
    }

    public BookingSourceFilter source() {
        if (source == null) {
            setSource(new BookingSourceFilter());
        }
        return source;
    }

    public void setSource(BookingSourceFilter source) {
        this.source = source;
    }

    public BooleanFilter getIsOverbook() {
        return isOverbook;
    }

    public Optional<BooleanFilter> optionalIsOverbook() {
        return Optional.ofNullable(isOverbook);
    }

    public BooleanFilter isOverbook() {
        if (isOverbook == null) {
            setIsOverbook(new BooleanFilter());
        }
        return isOverbook;
    }

    public void setIsOverbook(BooleanFilter isOverbook) {
        this.isOverbook = isOverbook;
    }

    public BooleanFilter getIsSkipped() {
        return isSkipped;
    }

    public Optional<BooleanFilter> optionalIsSkipped() {
        return Optional.ofNullable(isSkipped);
    }

    public BooleanFilter isSkipped() {
        if (isSkipped == null) {
            setIsSkipped(new BooleanFilter());
        }
        return isSkipped;
    }

    public void setIsSkipped(BooleanFilter isSkipped) {
        this.isSkipped = isSkipped;
    }

    public StringFilter getCancellationReason() {
        return cancellationReason;
    }

    public Optional<StringFilter> optionalCancellationReason() {
        return Optional.ofNullable(cancellationReason);
    }

    public StringFilter cancellationReason() {
        if (cancellationReason == null) {
            setCancellationReason(new StringFilter());
        }
        return cancellationReason;
    }

    public void setCancellationReason(StringFilter cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public InstantFilter getExpiresAt() {
        return expiresAt;
    }

    public Optional<InstantFilter> optionalExpiresAt() {
        return Optional.ofNullable(expiresAt);
    }

    public InstantFilter expiresAt() {
        if (expiresAt == null) {
            setExpiresAt(new InstantFilter());
        }
        return expiresAt;
    }

    public void setExpiresAt(InstantFilter expiresAt) {
        this.expiresAt = expiresAt;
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

    public LongFilter getProfileId() {
        return profileId;
    }

    public Optional<LongFilter> optionalProfileId() {
        return Optional.ofNullable(profileId);
    }

    public LongFilter profileId() {
        if (profileId == null) {
            setProfileId(new LongFilter());
        }
        return profileId;
    }

    public void setProfileId(LongFilter profileId) {
        this.profileId = profileId;
    }

    public LongFilter getAccountId() {
        return accountId;
    }

    public Optional<LongFilter> optionalAccountId() {
        return Optional.ofNullable(accountId);
    }

    public LongFilter accountId() {
        if (accountId == null) {
            setAccountId(new LongFilter());
        }
        return accountId;
    }

    public void setAccountId(LongFilter accountId) {
        this.accountId = accountId;
    }

    public LongFilter getVisitTypeServiceId() {
        return visitTypeServiceId;
    }

    public Optional<LongFilter> optionalVisitTypeServiceId() {
        return Optional.ofNullable(visitTypeServiceId);
    }

    public LongFilter visitTypeServiceId() {
        if (visitTypeServiceId == null) {
            setVisitTypeServiceId(new LongFilter());
        }
        return visitTypeServiceId;
    }

    public void setVisitTypeServiceId(LongFilter visitTypeServiceId) {
        this.visitTypeServiceId = visitTypeServiceId;
    }

    public LongFilter getParentBookingId() {
        return parentBookingId;
    }

    public Optional<LongFilter> optionalParentBookingId() {
        return Optional.ofNullable(parentBookingId);
    }

    public LongFilter parentBookingId() {
        if (parentBookingId == null) {
            setParentBookingId(new LongFilter());
        }
        return parentBookingId;
    }

    public void setParentBookingId(LongFilter parentBookingId) {
        this.parentBookingId = parentBookingId;
    }

    public LongFilter getPolicyVersionId() {
        return policyVersionId;
    }

    public Optional<LongFilter> optionalPolicyVersionId() {
        return Optional.ofNullable(policyVersionId);
    }

    public LongFilter policyVersionId() {
        if (policyVersionId == null) {
            setPolicyVersionId(new LongFilter());
        }
        return policyVersionId;
    }

    public void setPolicyVersionId(LongFilter policyVersionId) {
        this.policyVersionId = policyVersionId;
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
        final BookingCriteria that = (BookingCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(state, that.state) &&
            Objects.equals(queueNumber, that.queueNumber) &&
            Objects.equals(queuePosition, that.queuePosition) &&
            Objects.equals(source, that.source) &&
            Objects.equals(isOverbook, that.isOverbook) &&
            Objects.equals(isSkipped, that.isSkipped) &&
            Objects.equals(cancellationReason, that.cancellationReason) &&
            Objects.equals(expiresAt, that.expiresAt) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(shiftInstanceId, that.shiftInstanceId) &&
            Objects.equals(profileId, that.profileId) &&
            Objects.equals(accountId, that.accountId) &&
            Objects.equals(visitTypeServiceId, that.visitTypeServiceId) &&
            Objects.equals(parentBookingId, that.parentBookingId) &&
            Objects.equals(policyVersionId, that.policyVersionId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            state,
            queueNumber,
            queuePosition,
            source,
            isOverbook,
            isSkipped,
            cancellationReason,
            expiresAt,
            clientId,
            clinicId,
            shiftInstanceId,
            profileId,
            accountId,
            visitTypeServiceId,
            parentBookingId,
            policyVersionId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalState().map(f -> "state=" + f + ", ").orElse("") +
            optionalQueueNumber().map(f -> "queueNumber=" + f + ", ").orElse("") +
            optionalQueuePosition().map(f -> "queuePosition=" + f + ", ").orElse("") +
            optionalSource().map(f -> "source=" + f + ", ").orElse("") +
            optionalIsOverbook().map(f -> "isOverbook=" + f + ", ").orElse("") +
            optionalIsSkipped().map(f -> "isSkipped=" + f + ", ").orElse("") +
            optionalCancellationReason().map(f -> "cancellationReason=" + f + ", ").orElse("") +
            optionalExpiresAt().map(f -> "expiresAt=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalShiftInstanceId().map(f -> "shiftInstanceId=" + f + ", ").orElse("") +
            optionalProfileId().map(f -> "profileId=" + f + ", ").orElse("") +
            optionalAccountId().map(f -> "accountId=" + f + ", ").orElse("") +
            optionalVisitTypeServiceId().map(f -> "visitTypeServiceId=" + f + ", ").orElse("") +
            optionalParentBookingId().map(f -> "parentBookingId=" + f + ", ").orElse("") +
            optionalPolicyVersionId().map(f -> "policyVersionId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

package com.remotiex.clinicos.service.criteria;

import com.remotiex.clinicos.domain.enumeration.MessageChannel;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.ClinicMessage} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.ClinicMessageResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /clinic-messages?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicMessageCriteria implements Serializable, Criteria {

    /**
     * Class for filtering MessageChannel
     */
    public static class MessageChannelFilter extends Filter<MessageChannel> {

        public MessageChannelFilter() {}

        public MessageChannelFilter(MessageChannelFilter filter) {
            super(filter);
        }

        @Override
        public MessageChannelFilter copy() {
            return new MessageChannelFilter(this);
        }
    }

    /**
     * Class for filtering MessageStatus
     */
    public static class MessageStatusFilter extends Filter<MessageStatus> {

        public MessageStatusFilter() {}

        public MessageStatusFilter(MessageStatusFilter filter) {
            super(filter);
        }

        @Override
        public MessageStatusFilter copy() {
            return new MessageStatusFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private MessageChannelFilter channel;

    private StringFilter purpose;

    private StringFilter toPhone;

    private StringFilter templateKey;

    private MessageStatusFilter status;

    private BigDecimalFilter cost;

    private LongFilter clinicId;

    private LongFilter bookingId;

    private Boolean distinct;

    public ClinicMessageCriteria() {}

    public ClinicMessageCriteria(ClinicMessageCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.channel = other.optionalChannel().map(MessageChannelFilter::copy).orElse(null);
        this.purpose = other.optionalPurpose().map(StringFilter::copy).orElse(null);
        this.toPhone = other.optionalToPhone().map(StringFilter::copy).orElse(null);
        this.templateKey = other.optionalTemplateKey().map(StringFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(MessageStatusFilter::copy).orElse(null);
        this.cost = other.optionalCost().map(BigDecimalFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.bookingId = other.optionalBookingId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ClinicMessageCriteria copy() {
        return new ClinicMessageCriteria(this);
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

    public MessageChannelFilter getChannel() {
        return channel;
    }

    public Optional<MessageChannelFilter> optionalChannel() {
        return Optional.ofNullable(channel);
    }

    public MessageChannelFilter channel() {
        if (channel == null) {
            setChannel(new MessageChannelFilter());
        }
        return channel;
    }

    public void setChannel(MessageChannelFilter channel) {
        this.channel = channel;
    }

    public StringFilter getPurpose() {
        return purpose;
    }

    public Optional<StringFilter> optionalPurpose() {
        return Optional.ofNullable(purpose);
    }

    public StringFilter purpose() {
        if (purpose == null) {
            setPurpose(new StringFilter());
        }
        return purpose;
    }

    public void setPurpose(StringFilter purpose) {
        this.purpose = purpose;
    }

    public StringFilter getToPhone() {
        return toPhone;
    }

    public Optional<StringFilter> optionalToPhone() {
        return Optional.ofNullable(toPhone);
    }

    public StringFilter toPhone() {
        if (toPhone == null) {
            setToPhone(new StringFilter());
        }
        return toPhone;
    }

    public void setToPhone(StringFilter toPhone) {
        this.toPhone = toPhone;
    }

    public StringFilter getTemplateKey() {
        return templateKey;
    }

    public Optional<StringFilter> optionalTemplateKey() {
        return Optional.ofNullable(templateKey);
    }

    public StringFilter templateKey() {
        if (templateKey == null) {
            setTemplateKey(new StringFilter());
        }
        return templateKey;
    }

    public void setTemplateKey(StringFilter templateKey) {
        this.templateKey = templateKey;
    }

    public MessageStatusFilter getStatus() {
        return status;
    }

    public Optional<MessageStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public MessageStatusFilter status() {
        if (status == null) {
            setStatus(new MessageStatusFilter());
        }
        return status;
    }

    public void setStatus(MessageStatusFilter status) {
        this.status = status;
    }

    public BigDecimalFilter getCost() {
        return cost;
    }

    public Optional<BigDecimalFilter> optionalCost() {
        return Optional.ofNullable(cost);
    }

    public BigDecimalFilter cost() {
        if (cost == null) {
            setCost(new BigDecimalFilter());
        }
        return cost;
    }

    public void setCost(BigDecimalFilter cost) {
        this.cost = cost;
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
        final ClinicMessageCriteria that = (ClinicMessageCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(channel, that.channel) &&
            Objects.equals(purpose, that.purpose) &&
            Objects.equals(toPhone, that.toPhone) &&
            Objects.equals(templateKey, that.templateKey) &&
            Objects.equals(status, that.status) &&
            Objects.equals(cost, that.cost) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(bookingId, that.bookingId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, channel, purpose, toPhone, templateKey, status, cost, clinicId, bookingId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicMessageCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalChannel().map(f -> "channel=" + f + ", ").orElse("") +
            optionalPurpose().map(f -> "purpose=" + f + ", ").orElse("") +
            optionalToPhone().map(f -> "toPhone=" + f + ", ").orElse("") +
            optionalTemplateKey().map(f -> "templateKey=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalCost().map(f -> "cost=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalBookingId().map(f -> "bookingId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

package com.remotiex.clinicos.service.criteria;

import com.remotiex.clinicos.domain.enumeration.ReceiptDelivery;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.remotiex.clinicos.domain.Receipt} entity. This class is used
 * in {@link com.remotiex.clinicos.web.rest.ReceiptResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /receipts?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReceiptCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ReceiptDelivery
     */
    public static class ReceiptDeliveryFilter extends Filter<ReceiptDelivery> {

        public ReceiptDeliveryFilter() {}

        public ReceiptDeliveryFilter(ReceiptDeliveryFilter filter) {
            super(filter);
        }

        @Override
        public ReceiptDeliveryFilter copy() {
            return new ReceiptDeliveryFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LongFilter receiptNo;

    private IntegerFilter version;

    private BigDecimalFilter amount;

    private StringFilter publicToken;

    private ReceiptDeliveryFilter delivery;

    private InstantFilter deliveredAt;

    private LongFilter clinicId;

    private LongFilter paymentId;

    private LongFilter supersedesReceiptId;

    private LongFilter messageId;

    private Boolean distinct;

    public ReceiptCriteria() {}

    public ReceiptCriteria(ReceiptCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.receiptNo = other.optionalReceiptNo().map(LongFilter::copy).orElse(null);
        this.version = other.optionalVersion().map(IntegerFilter::copy).orElse(null);
        this.amount = other.optionalAmount().map(BigDecimalFilter::copy).orElse(null);
        this.publicToken = other.optionalPublicToken().map(StringFilter::copy).orElse(null);
        this.delivery = other.optionalDelivery().map(ReceiptDeliveryFilter::copy).orElse(null);
        this.deliveredAt = other.optionalDeliveredAt().map(InstantFilter::copy).orElse(null);
        this.clinicId = other.optionalClinicId().map(LongFilter::copy).orElse(null);
        this.paymentId = other.optionalPaymentId().map(LongFilter::copy).orElse(null);
        this.supersedesReceiptId = other.optionalSupersedesReceiptId().map(LongFilter::copy).orElse(null);
        this.messageId = other.optionalMessageId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ReceiptCriteria copy() {
        return new ReceiptCriteria(this);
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

    public LongFilter getReceiptNo() {
        return receiptNo;
    }

    public Optional<LongFilter> optionalReceiptNo() {
        return Optional.ofNullable(receiptNo);
    }

    public LongFilter receiptNo() {
        if (receiptNo == null) {
            setReceiptNo(new LongFilter());
        }
        return receiptNo;
    }

    public void setReceiptNo(LongFilter receiptNo) {
        this.receiptNo = receiptNo;
    }

    public IntegerFilter getVersion() {
        return version;
    }

    public Optional<IntegerFilter> optionalVersion() {
        return Optional.ofNullable(version);
    }

    public IntegerFilter version() {
        if (version == null) {
            setVersion(new IntegerFilter());
        }
        return version;
    }

    public void setVersion(IntegerFilter version) {
        this.version = version;
    }

    public BigDecimalFilter getAmount() {
        return amount;
    }

    public Optional<BigDecimalFilter> optionalAmount() {
        return Optional.ofNullable(amount);
    }

    public BigDecimalFilter amount() {
        if (amount == null) {
            setAmount(new BigDecimalFilter());
        }
        return amount;
    }

    public void setAmount(BigDecimalFilter amount) {
        this.amount = amount;
    }

    public StringFilter getPublicToken() {
        return publicToken;
    }

    public Optional<StringFilter> optionalPublicToken() {
        return Optional.ofNullable(publicToken);
    }

    public StringFilter publicToken() {
        if (publicToken == null) {
            setPublicToken(new StringFilter());
        }
        return publicToken;
    }

    public void setPublicToken(StringFilter publicToken) {
        this.publicToken = publicToken;
    }

    public ReceiptDeliveryFilter getDelivery() {
        return delivery;
    }

    public Optional<ReceiptDeliveryFilter> optionalDelivery() {
        return Optional.ofNullable(delivery);
    }

    public ReceiptDeliveryFilter delivery() {
        if (delivery == null) {
            setDelivery(new ReceiptDeliveryFilter());
        }
        return delivery;
    }

    public void setDelivery(ReceiptDeliveryFilter delivery) {
        this.delivery = delivery;
    }

    public InstantFilter getDeliveredAt() {
        return deliveredAt;
    }

    public Optional<InstantFilter> optionalDeliveredAt() {
        return Optional.ofNullable(deliveredAt);
    }

    public InstantFilter deliveredAt() {
        if (deliveredAt == null) {
            setDeliveredAt(new InstantFilter());
        }
        return deliveredAt;
    }

    public void setDeliveredAt(InstantFilter deliveredAt) {
        this.deliveredAt = deliveredAt;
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

    public LongFilter getPaymentId() {
        return paymentId;
    }

    public Optional<LongFilter> optionalPaymentId() {
        return Optional.ofNullable(paymentId);
    }

    public LongFilter paymentId() {
        if (paymentId == null) {
            setPaymentId(new LongFilter());
        }
        return paymentId;
    }

    public void setPaymentId(LongFilter paymentId) {
        this.paymentId = paymentId;
    }

    public LongFilter getSupersedesReceiptId() {
        return supersedesReceiptId;
    }

    public Optional<LongFilter> optionalSupersedesReceiptId() {
        return Optional.ofNullable(supersedesReceiptId);
    }

    public LongFilter supersedesReceiptId() {
        if (supersedesReceiptId == null) {
            setSupersedesReceiptId(new LongFilter());
        }
        return supersedesReceiptId;
    }

    public void setSupersedesReceiptId(LongFilter supersedesReceiptId) {
        this.supersedesReceiptId = supersedesReceiptId;
    }

    public LongFilter getMessageId() {
        return messageId;
    }

    public Optional<LongFilter> optionalMessageId() {
        return Optional.ofNullable(messageId);
    }

    public LongFilter messageId() {
        if (messageId == null) {
            setMessageId(new LongFilter());
        }
        return messageId;
    }

    public void setMessageId(LongFilter messageId) {
        this.messageId = messageId;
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
        final ReceiptCriteria that = (ReceiptCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(receiptNo, that.receiptNo) &&
            Objects.equals(version, that.version) &&
            Objects.equals(amount, that.amount) &&
            Objects.equals(publicToken, that.publicToken) &&
            Objects.equals(delivery, that.delivery) &&
            Objects.equals(deliveredAt, that.deliveredAt) &&
            Objects.equals(clinicId, that.clinicId) &&
            Objects.equals(paymentId, that.paymentId) &&
            Objects.equals(supersedesReceiptId, that.supersedesReceiptId) &&
            Objects.equals(messageId, that.messageId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            receiptNo,
            version,
            amount,
            publicToken,
            delivery,
            deliveredAt,
            clinicId,
            paymentId,
            supersedesReceiptId,
            messageId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReceiptCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalReceiptNo().map(f -> "receiptNo=" + f + ", ").orElse("") +
            optionalVersion().map(f -> "version=" + f + ", ").orElse("") +
            optionalAmount().map(f -> "amount=" + f + ", ").orElse("") +
            optionalPublicToken().map(f -> "publicToken=" + f + ", ").orElse("") +
            optionalDelivery().map(f -> "delivery=" + f + ", ").orElse("") +
            optionalDeliveredAt().map(f -> "deliveredAt=" + f + ", ").orElse("") +
            optionalClinicId().map(f -> "clinicId=" + f + ", ").orElse("") +
            optionalPaymentId().map(f -> "paymentId=" + f + ", ").orElse("") +
            optionalSupersedesReceiptId().map(f -> "supersedesReceiptId=" + f + ", ").orElse("") +
            optionalMessageId().map(f -> "messageId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}

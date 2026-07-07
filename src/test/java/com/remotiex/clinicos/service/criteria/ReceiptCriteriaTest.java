package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ReceiptCriteriaTest {

    @Test
    void newReceiptCriteriaHasAllFiltersNullTest() {
        var receiptCriteria = new ReceiptCriteria();
        assertThat(receiptCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void receiptCriteriaFluentMethodsCreatesFiltersTest() {
        var receiptCriteria = new ReceiptCriteria();

        setAllFilters(receiptCriteria);

        assertThat(receiptCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void receiptCriteriaCopyCreatesNullFilterTest() {
        var receiptCriteria = new ReceiptCriteria();
        var copy = receiptCriteria.copy();

        assertThat(receiptCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(receiptCriteria)
        );
    }

    @Test
    void receiptCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var receiptCriteria = new ReceiptCriteria();
        setAllFilters(receiptCriteria);

        var copy = receiptCriteria.copy();

        assertThat(receiptCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(receiptCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var receiptCriteria = new ReceiptCriteria();

        assertThat(receiptCriteria).hasToString("ReceiptCriteria{}");
    }

    private static void setAllFilters(ReceiptCriteria receiptCriteria) {
        receiptCriteria.id();
        receiptCriteria.receiptNo();
        receiptCriteria.version();
        receiptCriteria.amount();
        receiptCriteria.publicToken();
        receiptCriteria.delivery();
        receiptCriteria.deliveredAt();
        receiptCriteria.clinicId();
        receiptCriteria.paymentId();
        receiptCriteria.supersedesReceiptId();
        receiptCriteria.messageId();
        receiptCriteria.distinct();
    }

    private static Condition<ReceiptCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getReceiptNo()) &&
                condition.apply(criteria.getVersion()) &&
                condition.apply(criteria.getAmount()) &&
                condition.apply(criteria.getPublicToken()) &&
                condition.apply(criteria.getDelivery()) &&
                condition.apply(criteria.getDeliveredAt()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getPaymentId()) &&
                condition.apply(criteria.getSupersedesReceiptId()) &&
                condition.apply(criteria.getMessageId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ReceiptCriteria> copyFiltersAre(ReceiptCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getReceiptNo(), copy.getReceiptNo()) &&
                condition.apply(criteria.getVersion(), copy.getVersion()) &&
                condition.apply(criteria.getAmount(), copy.getAmount()) &&
                condition.apply(criteria.getPublicToken(), copy.getPublicToken()) &&
                condition.apply(criteria.getDelivery(), copy.getDelivery()) &&
                condition.apply(criteria.getDeliveredAt(), copy.getDeliveredAt()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getPaymentId(), copy.getPaymentId()) &&
                condition.apply(criteria.getSupersedesReceiptId(), copy.getSupersedesReceiptId()) &&
                condition.apply(criteria.getMessageId(), copy.getMessageId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

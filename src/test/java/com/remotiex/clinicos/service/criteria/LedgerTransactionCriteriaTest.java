package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class LedgerTransactionCriteriaTest {

    @Test
    void newLedgerTransactionCriteriaHasAllFiltersNullTest() {
        var ledgerTransactionCriteria = new LedgerTransactionCriteria();
        assertThat(ledgerTransactionCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void ledgerTransactionCriteriaFluentMethodsCreatesFiltersTest() {
        var ledgerTransactionCriteria = new LedgerTransactionCriteria();

        setAllFilters(ledgerTransactionCriteria);

        assertThat(ledgerTransactionCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void ledgerTransactionCriteriaCopyCreatesNullFilterTest() {
        var ledgerTransactionCriteria = new LedgerTransactionCriteria();
        var copy = ledgerTransactionCriteria.copy();

        assertThat(ledgerTransactionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(ledgerTransactionCriteria)
        );
    }

    @Test
    void ledgerTransactionCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var ledgerTransactionCriteria = new LedgerTransactionCriteria();
        setAllFilters(ledgerTransactionCriteria);

        var copy = ledgerTransactionCriteria.copy();

        assertThat(ledgerTransactionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(ledgerTransactionCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var ledgerTransactionCriteria = new LedgerTransactionCriteria();

        assertThat(ledgerTransactionCriteria).hasToString("LedgerTransactionCriteria{}");
    }

    private static void setAllFilters(LedgerTransactionCriteria ledgerTransactionCriteria) {
        ledgerTransactionCriteria.id();
        ledgerTransactionCriteria.kind();
        ledgerTransactionCriteria.overrideReason();
        ledgerTransactionCriteria.at();
        ledgerTransactionCriteria.clientId();
        ledgerTransactionCriteria.clinicId();
        ledgerTransactionCriteria.bookingId();
        ledgerTransactionCriteria.shiftInstanceId();
        ledgerTransactionCriteria.reversesTransactionId();
        ledgerTransactionCriteria.createdById();
        ledgerTransactionCriteria.distinct();
    }

    private static Condition<LedgerTransactionCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getKind()) &&
                condition.apply(criteria.getOverrideReason()) &&
                condition.apply(criteria.getAt()) &&
                condition.apply(criteria.getClientId()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getBookingId()) &&
                condition.apply(criteria.getShiftInstanceId()) &&
                condition.apply(criteria.getReversesTransactionId()) &&
                condition.apply(criteria.getCreatedById()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<LedgerTransactionCriteria> copyFiltersAre(
        LedgerTransactionCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getKind(), copy.getKind()) &&
                condition.apply(criteria.getOverrideReason(), copy.getOverrideReason()) &&
                condition.apply(criteria.getAt(), copy.getAt()) &&
                condition.apply(criteria.getClientId(), copy.getClientId()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getBookingId(), copy.getBookingId()) &&
                condition.apply(criteria.getShiftInstanceId(), copy.getShiftInstanceId()) &&
                condition.apply(criteria.getReversesTransactionId(), copy.getReversesTransactionId()) &&
                condition.apply(criteria.getCreatedById(), copy.getCreatedById()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class BookingCriteriaTest {

    @Test
    void newBookingCriteriaHasAllFiltersNullTest() {
        var bookingCriteria = new BookingCriteria();
        assertThat(bookingCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void bookingCriteriaFluentMethodsCreatesFiltersTest() {
        var bookingCriteria = new BookingCriteria();

        setAllFilters(bookingCriteria);

        assertThat(bookingCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void bookingCriteriaCopyCreatesNullFilterTest() {
        var bookingCriteria = new BookingCriteria();
        var copy = bookingCriteria.copy();

        assertThat(bookingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(bookingCriteria)
        );
    }

    @Test
    void bookingCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var bookingCriteria = new BookingCriteria();
        setAllFilters(bookingCriteria);

        var copy = bookingCriteria.copy();

        assertThat(bookingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(bookingCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var bookingCriteria = new BookingCriteria();

        assertThat(bookingCriteria).hasToString("BookingCriteria{}");
    }

    private static void setAllFilters(BookingCriteria bookingCriteria) {
        bookingCriteria.id();
        bookingCriteria.state();
        bookingCriteria.queueNumber();
        bookingCriteria.queuePosition();
        bookingCriteria.source();
        bookingCriteria.isOverbook();
        bookingCriteria.isSkipped();
        bookingCriteria.cancellationReason();
        bookingCriteria.expiresAt();
        bookingCriteria.clientId();
        bookingCriteria.clinicId();
        bookingCriteria.shiftInstanceId();
        bookingCriteria.profileId();
        bookingCriteria.accountId();
        bookingCriteria.visitTypeServiceId();
        bookingCriteria.parentBookingId();
        bookingCriteria.policyVersionId();
        bookingCriteria.distinct();
    }

    private static Condition<BookingCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getState()) &&
                condition.apply(criteria.getQueueNumber()) &&
                condition.apply(criteria.getQueuePosition()) &&
                condition.apply(criteria.getSource()) &&
                condition.apply(criteria.getIsOverbook()) &&
                condition.apply(criteria.getIsSkipped()) &&
                condition.apply(criteria.getCancellationReason()) &&
                condition.apply(criteria.getExpiresAt()) &&
                condition.apply(criteria.getClientId()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getShiftInstanceId()) &&
                condition.apply(criteria.getProfileId()) &&
                condition.apply(criteria.getAccountId()) &&
                condition.apply(criteria.getVisitTypeServiceId()) &&
                condition.apply(criteria.getParentBookingId()) &&
                condition.apply(criteria.getPolicyVersionId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<BookingCriteria> copyFiltersAre(BookingCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getState(), copy.getState()) &&
                condition.apply(criteria.getQueueNumber(), copy.getQueueNumber()) &&
                condition.apply(criteria.getQueuePosition(), copy.getQueuePosition()) &&
                condition.apply(criteria.getSource(), copy.getSource()) &&
                condition.apply(criteria.getIsOverbook(), copy.getIsOverbook()) &&
                condition.apply(criteria.getIsSkipped(), copy.getIsSkipped()) &&
                condition.apply(criteria.getCancellationReason(), copy.getCancellationReason()) &&
                condition.apply(criteria.getExpiresAt(), copy.getExpiresAt()) &&
                condition.apply(criteria.getClientId(), copy.getClientId()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getShiftInstanceId(), copy.getShiftInstanceId()) &&
                condition.apply(criteria.getProfileId(), copy.getProfileId()) &&
                condition.apply(criteria.getAccountId(), copy.getAccountId()) &&
                condition.apply(criteria.getVisitTypeServiceId(), copy.getVisitTypeServiceId()) &&
                condition.apply(criteria.getParentBookingId(), copy.getParentBookingId()) &&
                condition.apply(criteria.getPolicyVersionId(), copy.getPolicyVersionId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

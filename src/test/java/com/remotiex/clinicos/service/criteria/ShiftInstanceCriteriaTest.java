package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ShiftInstanceCriteriaTest {

    @Test
    void newShiftInstanceCriteriaHasAllFiltersNullTest() {
        var shiftInstanceCriteria = new ShiftInstanceCriteria();
        assertThat(shiftInstanceCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void shiftInstanceCriteriaFluentMethodsCreatesFiltersTest() {
        var shiftInstanceCriteria = new ShiftInstanceCriteria();

        setAllFilters(shiftInstanceCriteria);

        assertThat(shiftInstanceCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void shiftInstanceCriteriaCopyCreatesNullFilterTest() {
        var shiftInstanceCriteria = new ShiftInstanceCriteria();
        var copy = shiftInstanceCriteria.copy();

        assertThat(shiftInstanceCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(shiftInstanceCriteria)
        );
    }

    @Test
    void shiftInstanceCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var shiftInstanceCriteria = new ShiftInstanceCriteria();
        setAllFilters(shiftInstanceCriteria);

        var copy = shiftInstanceCriteria.copy();

        assertThat(shiftInstanceCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(shiftInstanceCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var shiftInstanceCriteria = new ShiftInstanceCriteria();

        assertThat(shiftInstanceCriteria).hasToString("ShiftInstanceCriteria{}");
    }

    private static void setAllFilters(ShiftInstanceCriteria shiftInstanceCriteria) {
        shiftInstanceCriteria.id();
        shiftInstanceCriteria.date();
        shiftInstanceCriteria.startTime();
        shiftInstanceCriteria.endTime();
        shiftInstanceCriteria.capacity();
        shiftInstanceCriteria.status();
        shiftInstanceCriteria.nextQueueNumber();
        shiftInstanceCriteria.clinicId();
        shiftInstanceCriteria.templateId();
        shiftInstanceCriteria.doctorMemberId();
        shiftInstanceCriteria.substituteMemberId();
        shiftInstanceCriteria.distinct();
    }

    private static Condition<ShiftInstanceCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getStartTime()) &&
                condition.apply(criteria.getEndTime()) &&
                condition.apply(criteria.getCapacity()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getNextQueueNumber()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getTemplateId()) &&
                condition.apply(criteria.getDoctorMemberId()) &&
                condition.apply(criteria.getSubstituteMemberId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ShiftInstanceCriteria> copyFiltersAre(
        ShiftInstanceCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getStartTime(), copy.getStartTime()) &&
                condition.apply(criteria.getEndTime(), copy.getEndTime()) &&
                condition.apply(criteria.getCapacity(), copy.getCapacity()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getNextQueueNumber(), copy.getNextQueueNumber()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getTemplateId(), copy.getTemplateId()) &&
                condition.apply(criteria.getDoctorMemberId(), copy.getDoctorMemberId()) &&
                condition.apply(criteria.getSubstituteMemberId(), copy.getSubstituteMemberId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

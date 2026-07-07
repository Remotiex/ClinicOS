package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PatientAccountCriteriaTest {

    @Test
    void newPatientAccountCriteriaHasAllFiltersNullTest() {
        var patientAccountCriteria = new PatientAccountCriteria();
        assertThat(patientAccountCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void patientAccountCriteriaFluentMethodsCreatesFiltersTest() {
        var patientAccountCriteria = new PatientAccountCriteria();

        setAllFilters(patientAccountCriteria);

        assertThat(patientAccountCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void patientAccountCriteriaCopyCreatesNullFilterTest() {
        var patientAccountCriteria = new PatientAccountCriteria();
        var copy = patientAccountCriteria.copy();

        assertThat(patientAccountCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(patientAccountCriteria)
        );
    }

    @Test
    void patientAccountCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var patientAccountCriteria = new PatientAccountCriteria();
        setAllFilters(patientAccountCriteria);

        var copy = patientAccountCriteria.copy();

        assertThat(patientAccountCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(patientAccountCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var patientAccountCriteria = new PatientAccountCriteria();

        assertThat(patientAccountCriteria).hasToString("PatientAccountCriteria{}");
    }

    private static void setAllFilters(PatientAccountCriteria patientAccountCriteria) {
        patientAccountCriteria.id();
        patientAccountCriteria.phone();
        patientAccountCriteria.isBlocked();
        patientAccountCriteria.blockReason();
        patientAccountCriteria.clinicId();
        patientAccountCriteria.distinct();
    }

    private static Condition<PatientAccountCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getPhone()) &&
                condition.apply(criteria.getIsBlocked()) &&
                condition.apply(criteria.getBlockReason()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PatientAccountCriteria> copyFiltersAre(
        PatientAccountCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getPhone(), copy.getPhone()) &&
                condition.apply(criteria.getIsBlocked(), copy.getIsBlocked()) &&
                condition.apply(criteria.getBlockReason(), copy.getBlockReason()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

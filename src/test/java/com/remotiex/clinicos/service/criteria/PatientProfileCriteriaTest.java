package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PatientProfileCriteriaTest {

    @Test
    void newPatientProfileCriteriaHasAllFiltersNullTest() {
        var patientProfileCriteria = new PatientProfileCriteria();
        assertThat(patientProfileCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void patientProfileCriteriaFluentMethodsCreatesFiltersTest() {
        var patientProfileCriteria = new PatientProfileCriteria();

        setAllFilters(patientProfileCriteria);

        assertThat(patientProfileCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void patientProfileCriteriaCopyCreatesNullFilterTest() {
        var patientProfileCriteria = new PatientProfileCriteria();
        var copy = patientProfileCriteria.copy();

        assertThat(patientProfileCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(patientProfileCriteria)
        );
    }

    @Test
    void patientProfileCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var patientProfileCriteria = new PatientProfileCriteria();
        setAllFilters(patientProfileCriteria);

        var copy = patientProfileCriteria.copy();

        assertThat(patientProfileCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(patientProfileCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var patientProfileCriteria = new PatientProfileCriteria();

        assertThat(patientProfileCriteria).hasToString("PatientProfileCriteria{}");
    }

    private static void setAllFilters(PatientProfileCriteria patientProfileCriteria) {
        patientProfileCriteria.id();
        patientProfileCriteria.fullName();
        patientProfileCriteria.birthYear();
        patientProfileCriteria.gender();
        patientProfileCriteria.clientId();
        patientProfileCriteria.fileNumber();
        patientProfileCriteria.clinicId();
        patientProfileCriteria.accountId();
        patientProfileCriteria.distinct();
    }

    private static Condition<PatientProfileCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFullName()) &&
                condition.apply(criteria.getBirthYear()) &&
                condition.apply(criteria.getGender()) &&
                condition.apply(criteria.getClientId()) &&
                condition.apply(criteria.getFileNumber()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getAccountId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PatientProfileCriteria> copyFiltersAre(
        PatientProfileCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFullName(), copy.getFullName()) &&
                condition.apply(criteria.getBirthYear(), copy.getBirthYear()) &&
                condition.apply(criteria.getGender(), copy.getGender()) &&
                condition.apply(criteria.getClientId(), copy.getClientId()) &&
                condition.apply(criteria.getFileNumber(), copy.getFileNumber()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getAccountId(), copy.getAccountId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

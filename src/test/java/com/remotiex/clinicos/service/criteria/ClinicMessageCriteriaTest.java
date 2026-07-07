package com.remotiex.clinicos.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ClinicMessageCriteriaTest {

    @Test
    void newClinicMessageCriteriaHasAllFiltersNullTest() {
        var clinicMessageCriteria = new ClinicMessageCriteria();
        assertThat(clinicMessageCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void clinicMessageCriteriaFluentMethodsCreatesFiltersTest() {
        var clinicMessageCriteria = new ClinicMessageCriteria();

        setAllFilters(clinicMessageCriteria);

        assertThat(clinicMessageCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void clinicMessageCriteriaCopyCreatesNullFilterTest() {
        var clinicMessageCriteria = new ClinicMessageCriteria();
        var copy = clinicMessageCriteria.copy();

        assertThat(clinicMessageCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(clinicMessageCriteria)
        );
    }

    @Test
    void clinicMessageCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var clinicMessageCriteria = new ClinicMessageCriteria();
        setAllFilters(clinicMessageCriteria);

        var copy = clinicMessageCriteria.copy();

        assertThat(clinicMessageCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(clinicMessageCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var clinicMessageCriteria = new ClinicMessageCriteria();

        assertThat(clinicMessageCriteria).hasToString("ClinicMessageCriteria{}");
    }

    private static void setAllFilters(ClinicMessageCriteria clinicMessageCriteria) {
        clinicMessageCriteria.id();
        clinicMessageCriteria.channel();
        clinicMessageCriteria.purpose();
        clinicMessageCriteria.toPhone();
        clinicMessageCriteria.templateKey();
        clinicMessageCriteria.status();
        clinicMessageCriteria.cost();
        clinicMessageCriteria.clinicId();
        clinicMessageCriteria.bookingId();
        clinicMessageCriteria.distinct();
    }

    private static Condition<ClinicMessageCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getChannel()) &&
                condition.apply(criteria.getPurpose()) &&
                condition.apply(criteria.getToPhone()) &&
                condition.apply(criteria.getTemplateKey()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getCost()) &&
                condition.apply(criteria.getClinicId()) &&
                condition.apply(criteria.getBookingId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ClinicMessageCriteria> copyFiltersAre(
        ClinicMessageCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getChannel(), copy.getChannel()) &&
                condition.apply(criteria.getPurpose(), copy.getPurpose()) &&
                condition.apply(criteria.getToPhone(), copy.getToPhone()) &&
                condition.apply(criteria.getTemplateKey(), copy.getTemplateKey()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getCost(), copy.getCost()) &&
                condition.apply(criteria.getClinicId(), copy.getClinicId()) &&
                condition.apply(criteria.getBookingId(), copy.getBookingId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}

package com.remotiex.clinicos.service.ex.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class SlugUtilExTest {

    @Test
    void aLongNameFitsTheColumn() {
        String slug = SlugUtilEx.generateUniqueSlug("Al Noor Clinic ".repeat(8), taken -> false);

        assertThat(slug).hasSizeLessThanOrEqualTo(60).startsWith("al-noor-clinic").doesNotEndWith("-");
    }

    @Test
    void aLongNameThatIsTakenStillFits() {
        String first = SlugUtilEx.generateUniqueSlug("a".repeat(120), taken -> false);
        String second = SlugUtilEx.generateUniqueSlug("a".repeat(120), Set.of(first)::contains);

        assertThat(second).hasSizeLessThanOrEqualTo(60).isNotEqualTo(first).endsWith("-2");
    }

    @Test
    void aShortNameStaysWhole() {
        assertThat(SlugUtilEx.generateUniqueSlug("Smile Dental", taken -> false)).isEqualTo("smile-dental");
    }
}

package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;

/**
 * What a clinic has of one feature.
 *
 * @param maximum for a counted feature that is on: how many, or null for no limit
 */
public record EntitlementEx(PlanFeature feature, boolean enabled, Integer maximum, Source source) {
    public enum Source {
        PACKAGE,
        /** Everything we sell, while the clinic is trying or hasn't chosen a package. */
        TRIAL,
        EXCEPTION,
        SWITCHED_OFF,
    }

    boolean covers(long count) {
        return enabled ? maximum == null || count <= maximum : count == 0;
    }

    boolean atLeast(EntitlementEx other) {
        if (!other.enabled) {
            return true;
        }
        return enabled && (maximum == null || (other.maximum != null && maximum >= other.maximum));
    }

    EntitlementEx better(EntitlementEx other) {
        return atLeast(other) ? this : other;
    }

    EntitlementEx from(Source newSource) {
        return new EntitlementEx(feature, enabled, maximum, newSource);
    }
}

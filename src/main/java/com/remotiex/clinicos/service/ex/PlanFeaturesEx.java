package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import java.util.EnumSet;
import java.util.Set;

/**
 * What a package can include. A feature gets a key only when packages differ by it or it needs a switch.
 *
 * <p>Never sold or limited: receptionists, exporting data, reading records, correcting payments, receipts, complaints and
 * the audit log.
 */
public final class PlanFeaturesEx {

    private static final Set<PlanFeature> COUNTED = EnumSet.of(PlanFeature.DOCTORS, PlanFeature.BRANCHES);

    /** The rest is part of the packages already, but the app can't do it yet. */
    private static final Set<PlanFeature> BUILT = EnumSet.of(PlanFeature.DOCTORS);

    private PlanFeaturesEx() {}

    /** True for a feature with a number, false for one that is only on or off. */
    public static boolean isCounted(PlanFeature feature) {
        return COUNTED.contains(feature);
    }

    public static boolean isBuilt(PlanFeature feature) {
        return BUILT.contains(feature);
    }
}

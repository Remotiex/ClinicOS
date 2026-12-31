package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SwitchMode;
import java.time.Instant;
import java.util.List;

/**
 * A feature that packages can include.
 *
 * @param counted it has a number, and no switch
 * @param built false while the app can't do it yet
 * @param included clinics whose package or trial includes it, whatever the switch says
 * @param clinics the chosen ones, while the switch is CHOSEN
 */
public record FeatureDtoEx(
    PlanFeature feature,
    boolean counted,
    boolean built,
    long included,
    SwitchMode mode,
    List<Clinic> clinics,
    String reason,
    Instant updatedAt,
    String updatedBy
) {
    public record Clinic(Long id, String name) {}
}

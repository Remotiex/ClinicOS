package com.remotiex.clinicos.web.rest.ex.vm;

import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * A doctor compensation agreement. {@code paramsJson} carries model-specific terms
 * (e.g. {@code {"doctor_pct":60}} or {@code {"rent_per_shift":500}}). {@code collectionBy} applies to
 * SHIFT_RENT (who collects the cash → settlement direction).
 */
public class CompensationVM {

    @NotNull
    private CompModel model;

    @NotBlank
    private String paramsJson;

    private CollectionBy collectionBy;

    @NotNull
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    public CompModel getModel() {
        return model;
    }

    public void setModel(CompModel model) {
        this.model = model;
    }

    public String getParamsJson() {
        return paramsJson;
    }

    public void setParamsJson(String paramsJson) {
        this.paramsJson = paramsJson;
    }

    public CollectionBy getCollectionBy() {
        return collectionBy;
    }

    public void setCollectionBy(CollectionBy collectionBy) {
        this.collectionBy = collectionBy;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }
}

package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.FeatureServiceEx;
import com.remotiex.clinicos.service.ex.dto.PublicOfferDtoEx;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** PUBLIC: how long a new clinic can try ClinicOS. */
@RestController
@RequestMapping("/api/ex/public/offer")
public class PublicOfferResourceEx {

    private final FeatureServiceEx features;

    public PublicOfferResourceEx(FeatureServiceEx features) {
        this.features = features;
    }

    @GetMapping
    public PublicOfferDtoEx get() {
        return new PublicOfferDtoEx(features.settings().trialDays());
    }
}

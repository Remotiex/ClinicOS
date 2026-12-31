package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.service.ex.FeatureServiceEx;
import com.remotiex.clinicos.service.ex.dto.AppReleaseDtoEx;
import com.remotiex.clinicos.service.ex.dto.FeatureDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionSettingsDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AppReleaseVM;
import com.remotiex.clinicos.web.rest.ex.vm.FeatureSwitchVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionSettingsVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Settings for all of ClinicOS. {@code SecurityConfigurationEx} lets the whole team look, and only admins change them. */
@RestController
@RequestMapping("/api/admin/ex")
public class AdminFeatureResourceEx {

    private final FeatureServiceEx features;

    public AdminFeatureResourceEx(FeatureServiceEx features) {
        this.features = features;
    }

    @GetMapping("/features")
    public List<FeatureDtoEx> list() {
        return features.list();
    }

    @PutMapping("/features/{feature}")
    public List<FeatureDtoEx> setSwitch(@PathVariable PlanFeature feature, @Valid @RequestBody FeatureSwitchVM vm) {
        return features.setSwitch(feature, vm);
    }

    @GetMapping("/app-releases")
    public List<AppReleaseDtoEx> appReleases() {
        return features.appReleases();
    }

    @PutMapping("/app-releases/{platform}")
    public List<AppReleaseDtoEx> setAppRelease(@PathVariable AppPlatform platform, @Valid @RequestBody AppReleaseVM vm) {
        return features.setAppRelease(platform, vm);
    }

    @GetMapping("/subscription-settings")
    public SubscriptionSettingsDtoEx settings() {
        return features.settings();
    }

    @PutMapping("/subscription-settings")
    public SubscriptionSettingsDtoEx setSettings(@Valid @RequestBody SubscriptionSettingsVM vm) {
        return features.setSettings(vm);
    }
}

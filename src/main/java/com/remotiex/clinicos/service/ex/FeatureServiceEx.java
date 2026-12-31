package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.AppRelease;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.EntitlementOverride;
import com.remotiex.clinicos.domain.FeatureSwitch;
import com.remotiex.clinicos.domain.FeatureSwitchClinic;
import com.remotiex.clinicos.domain.SubscriptionSettings;
import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SwitchMode;
import com.remotiex.clinicos.repository.ex.AppReleaseRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.EntitlementOverrideRepositoryEx;
import com.remotiex.clinicos.repository.ex.FeatureSwitchClinicRepositoryEx;
import com.remotiex.clinicos.repository.ex.FeatureSwitchRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionSettingsRepositoryEx;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.security.SecurityUtils;
import com.remotiex.clinicos.service.ex.dto.AppReleaseDtoEx;
import com.remotiex.clinicos.service.ex.dto.FeatureDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionSettingsDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AppReleaseVM;
import com.remotiex.clinicos.web.rest.ex.vm.EntitlementExceptionVM;
import com.remotiex.clinicos.web.rest.ex.vm.FeatureSwitchVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionSettingsVM;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * What the ClinicOS team sets besides the packages: feature switches, exceptions for one clinic, the app versions that still
 * work, and how long trials and grace last. Guarded by {@code SecurityConfigurationEx}. Every change lands in the audit log.
 */
@Service
@Transactional
public class FeatureServiceEx {

    /** Operations can help a clinic for this long. Anything longer is an admin's decision. */
    static final int OPS_EXCEPTION_DAYS = 30;

    private static final String ENTITY_NAME = "feature";

    private final FeatureSwitchRepositoryEx switches;
    private final FeatureSwitchClinicRepositoryEx switchClinics;
    private final EntitlementOverrideRepositoryEx overrides;
    private final SubscriptionSettingsRepositoryEx settings;
    private final AppReleaseRepositoryEx releases;
    private final ClinicRepositoryEx clinics;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final EntitlementServiceEx entitlements;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;

    public FeatureServiceEx(
        FeatureSwitchRepositoryEx switches,
        FeatureSwitchClinicRepositoryEx switchClinics,
        EntitlementOverrideRepositoryEx overrides,
        SubscriptionSettingsRepositoryEx settings,
        AppReleaseRepositoryEx releases,
        ClinicRepositoryEx clinics,
        ClinicSubscriptionRepositoryEx subscriptions,
        EntitlementServiceEx entitlements,
        AuditLogRecorderEx audit,
        ClinicClockEx clock
    ) {
        this.switches = switches;
        this.switchClinics = switchClinics;
        this.overrides = overrides;
        this.settings = settings;
        this.releases = releases;
        this.clinics = clinics;
        this.subscriptions = subscriptions;
        this.entitlements = entitlements;
        this.audit = audit;
        this.clock = clock;
    }

    // --- Switches ---

    @Transactional(readOnly = true)
    public List<FeatureDtoEx> list() {
        Map<PlanFeature, FeatureSwitch> set = switches
            .findAll()
            .stream()
            .collect(Collectors.toMap(FeatureSwitch::getFeature, Function.identity()));
        Map<Long, List<FeatureDtoEx.Clinic>> chosen = switchClinics
            .findAllWithClinic()
            .stream()
            .collect(
                Collectors.groupingBy(
                    c -> c.getFeatureSwitch().getId(),
                    Collectors.mapping(c -> new FeatureDtoEx.Clinic(c.getClinic().getId(), c.getClinic().getName()), Collectors.toList())
                )
            );
        return Arrays.stream(PlanFeature.values())
            .map(feature -> {
                FeatureSwitch s = set.get(feature);
                boolean trying = entitlements
                    .onSale()
                    .stream()
                    .anyMatch(v -> entitlements.of(v).get(feature).enabled());
                return new FeatureDtoEx(
                    feature,
                    PlanFeaturesEx.isCounted(feature),
                    PlanFeaturesEx.isBuilt(feature),
                    subscriptions.countIncluding(feature, trying),
                    s == null ? SwitchMode.ON : s.getMode(),
                    s == null ? List.of() : chosen.getOrDefault(s.getId(), List.of()),
                    s == null ? null : s.getReason(),
                    s == null ? null : s.getUpdatedAt(),
                    s == null ? null : s.getUpdatedBy()
                );
            })
            .toList();
    }

    public List<FeatureDtoEx> setSwitch(PlanFeature feature, FeatureSwitchVM vm) {
        if (PlanFeaturesEx.isCounted(feature)) {
            throw refuse("A counted feature has a limit, not a switch", "noswitch");
        }
        Set<Long> ids = vm.mode() == SwitchMode.CHOSEN && vm.clinicIds() != null ? vm.clinicIds() : Set.of();
        if (vm.mode() == SwitchMode.CHOSEN && ids.isEmpty()) {
            throw refuse("Choose at least one clinic", "noclinics");
        }
        List<Clinic> chosen = clinics.findAllById(ids);
        if (chosen.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found");
        }
        FeatureSwitch existing = switches.findOneByFeature(feature).orElse(null);
        String before = "mode=" + (existing == null ? SwitchMode.ON : existing.getMode());
        FeatureSwitch s = existing == null ? new FeatureSwitch().feature(feature) : existing;
        s.mode(vm.mode()).reason(vm.reason().trim()).updatedAt(Instant.now()).updatedBy(login());
        switches.saveAndFlush(s);
        switchClinics.deleteBySwitch(s.getId());
        switchClinics.saveAll(
            chosen
                .stream()
                .map(c -> new FeatureSwitchClinic().featureSwitch(s).clinic(c))
                .toList()
        );
        switchClinics.flush();
        String named = ids.isEmpty() ? "" : ";clinics=" + ids.stream().sorted().map(String::valueOf).collect(Collectors.joining(","));
        audit.record(
            null,
            null,
            "FeatureSwitch",
            feature,
            "SWITCH",
            before,
            "mode=" + vm.mode() + named + "; reason=" + vm.reason().trim()
        );
        return list();
    }

    // --- One clinic ---

    /** Replaces an earlier exception for the same feature. */
    public void addException(Long clinicId, EntitlementExceptionVM vm) {
        Clinic clinic = clinics.findById(clinicId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));
        if (PlanFeaturesEx.isCounted(vm.feature()) ? !vm.enabled() : vm.maximum() != null) {
            throw refuse("This value doesn't fit the feature", "invalidvalues");
        }
        LocalDate today = clock.today();
        if (vm.lastDay() != null && vm.lastDay().isBefore(today)) {
            throw refuse("The last day must be today or later", "invalidday");
        }
        boolean admin = SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN);
        if (!admin && (vm.lastDay() == null || vm.lastDay().isAfter(today.plusDays(OPS_EXCEPTION_DAYS)))) {
            throw refuse("Only an admin can give an exception for longer than " + OPS_EXCEPTION_DAYS + " days", "exceptiontoolong");
        }
        // The lock keeps two people from adding one for the same feature at once.
        subscriptions.lockByClinic(clinicId);
        String before = overrides
            .findValid(clinicId, today)
            .stream()
            .filter(o -> o.getFeature() == vm.feature())
            .peek(o -> overrides.saveAndFlush(o.endedAt(Instant.now())))
            .map(FeatureServiceEx::describe)
            .collect(Collectors.joining(";"));
        EntitlementOverride added = overrides.saveAndFlush(
            new EntitlementOverride()
                .clinic(clinic)
                .feature(vm.feature())
                .enabled(vm.enabled())
                .maximum(vm.maximum())
                .lastDay(vm.lastDay())
                .reason(vm.reason().trim())
                .createdAt(Instant.now())
                .createdBy(login())
        );
        audit.record(
            clinic,
            null,
            "EntitlementOverride",
            added.getId(),
            "ADD_EXCEPTION",
            before.isEmpty() ? null : before,
            describe(added) + "; reason=" + added.getReason()
        );
    }

    public void endException(Long clinicId, Long exceptionId, String reason) {
        EntitlementOverride o = overrides
            .findOneByIdAndClinic_Id(exceptionId, clinicId)
            .filter(e -> e.getEndedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exception not found"));
        overrides.saveAndFlush(o.endedAt(Instant.now()));
        audit.record(
            o.getClinic(),
            null,
            "EntitlementOverride",
            exceptionId,
            "END_EXCEPTION",
            describe(o),
            "ended=true; reason=" + reason.trim()
        );
    }

    // --- App versions ---

    @Transactional(readOnly = true)
    public List<AppReleaseDtoEx> appReleases() {
        return Arrays.stream(AppPlatform.values())
            .map(p -> {
                AppRelease release = releases.findOneByPlatform(p).orElse(null);
                return new AppReleaseDtoEx(
                    p,
                    release == null ? null : release.getOldestVersion(),
                    release == null ? null : release.getNewestVersion()
                );
            })
            .toList();
    }

    public List<AppReleaseDtoEx> setAppRelease(AppPlatform platform, AppReleaseVM vm) {
        AppVersionEx oldest = AppVersionEx.parse(vm.oldestVersion()).orElse(null);
        AppVersionEx newest = AppVersionEx.parse(vm.newestVersion()).orElse(null);
        // Otherwise the app would be told to update to a version that doesn't work either.
        if (oldest != null && (newest == null || oldest.compareTo(newest) > 0)) {
            throw refuse("The oldest version can't be newer than the newest", "invalidversions");
        }
        AppRelease release = releases.findOneByPlatform(platform).orElseGet(() -> new AppRelease().platform(platform));
        String before = "oldest=" + release.getOldestVersion() + ";newest=" + release.getNewestVersion();
        releases.saveAndFlush(release.oldestVersion(vm.oldestVersion()).newestVersion(vm.newestVersion()));
        audit.record(
            null,
            null,
            "AppRelease",
            platform,
            "APP_VERSIONS",
            before,
            "oldest=" + vm.oldestVersion() + ";newest=" + vm.newestVersion()
        );
        return appReleases();
    }

    // --- Trial and grace ---

    @Transactional(readOnly = true)
    public SubscriptionSettingsDtoEx settings() {
        SubscriptionSettings s = settings.current();
        return new SubscriptionSettingsDtoEx(s.getTrialDays(), s.getGraceDays(), s.getUpdatedAt(), s.getUpdatedBy());
    }

    public SubscriptionSettingsDtoEx setSettings(SubscriptionSettingsVM vm) {
        SubscriptionSettings s = settings.lock();
        String before = "trialDays=" + s.getTrialDays() + ";graceDays=" + s.getGraceDays();
        s.trialDays(vm.trialDays()).graceDays(vm.graceDays()).updatedAt(Instant.now()).updatedBy(login());
        settings.saveAndFlush(s);
        audit.record(
            null,
            null,
            "SubscriptionSettings",
            1,
            "SETTINGS",
            before,
            "trialDays=" + vm.trialDays() + ";graceDays=" + vm.graceDays() + "; reason=" + vm.reason().trim()
        );
        subscriptions.raiseGrace(vm.graceDays());
        return settings();
    }

    // --- Shared ---

    static String describe(PlanFeature feature, boolean enabled, Integer maximum) {
        if (!enabled) {
            return "off";
        }
        if (!PlanFeaturesEx.isCounted(feature)) {
            return "on";
        }
        return maximum == null ? "no limit" : maximum.toString();
    }

    private static String describe(EntitlementOverride o) {
        return (
            o.getFeature() +
            "=" +
            describe(o.getFeature(), Boolean.TRUE.equals(o.getEnabled()), o.getMaximum()) +
            ";lastDay=" +
            (o.getLastDay() == null ? "none" : o.getLastDay())
        );
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM);
    }

    private static BadRequestAlertException refuse(String message, String key) {
        return new BadRequestAlertException(message, ENTITY_NAME, key);
    }
}

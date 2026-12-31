package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.EntitlementOverride;
import com.remotiex.clinicos.domain.PlanEntitlement;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.EntitlementOverrideRepositoryEx;
import com.remotiex.clinicos.repository.ex.FeatureSwitchRepositoryEx;
import com.remotiex.clinicos.repository.ex.PlanEntitlementRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanVersionRepositoryEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Decides which features a clinic has, and how many of what is counted. Nothing else reads a package's limits.
 *
 * <p>A valid exception counts first, then the clinic's package version. A feature that neither names is off. A switch that is
 * off wins over both. Going over a limit never takes anything away: callers only refuse adding more.
 */
@Service
@Transactional(readOnly = true)
public class EntitlementServiceEx {

    private final SubscriptionPlanVersionRepositoryEx versions;
    private final PlanEntitlementRepositoryEx entitlements;
    private final EntitlementOverrideRepositoryEx overrides;
    private final FeatureSwitchRepositoryEx switches;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final ClinicMemberRepositoryEx members;
    private final ClinicClockEx clock;

    public EntitlementServiceEx(
        SubscriptionPlanVersionRepositoryEx versions,
        PlanEntitlementRepositoryEx entitlements,
        EntitlementOverrideRepositoryEx overrides,
        FeatureSwitchRepositoryEx switches,
        ClinicSubscriptionRepositoryEx subscriptions,
        ClinicMemberRepositoryEx members,
        ClinicClockEx clock
    ) {
        this.versions = versions;
        this.entitlements = entitlements;
        this.overrides = overrides;
        this.switches = switches;
        this.subscriptions = subscriptions;
        this.members = members;
        this.clock = clock;
    }

    /** Refuses a clinic that doesn't have the feature. */
    public void require(Long clinicId, PlanFeature feature) {
        boolean has = subscriptions
            .findOneByClinic_Id(clinicId)
            .map(s -> of(s).get(feature).enabled())
            .orElse(false);
        if (!has) {
            throw notInPackage(feature);
        }
    }

    /** What the clinic has now. */
    public Map<PlanFeature, EntitlementEx> of(ClinicSubscription subscription) {
        SubscriptionPlanVersion version = subscription.getPlanVersion();
        if (!isTrying(subscription)) {
            return forClinic(subscription.getClinic().getId(), of(version));
        }
        // The best of what we sell, so that nothing is refused while trying.
        Map<PlanFeature, EntitlementEx> best = version == null ? none() : of(version);
        for (SubscriptionPlanVersion sold : onSale()) {
            of(sold).forEach((feature, value) -> best.merge(feature, value, EntitlementEx::better));
        }
        best.replaceAll((feature, value) -> value.from(EntitlementEx.Source.TRIAL));
        return forClinic(subscription.getClinic().getId(), best);
    }

    /** What the clinic would have with this version. */
    public Map<PlanFeature, EntitlementEx> with(Long clinicId, SubscriptionPlanVersion version) {
        return forClinic(clinicId, of(version));
    }

    /** What the version itself includes. */
    public Map<PlanFeature, EntitlementEx> of(SubscriptionPlanVersion version) {
        Map<PlanFeature, EntitlementEx> values = none();
        for (PlanEntitlement e : entitlements.findByPlanVersion_IdIn(List.of(version.getId()))) {
            boolean enabled = Boolean.TRUE.equals(e.getEnabled());
            values.put(e.getFeature(), new EntitlementEx(e.getFeature(), enabled, e.getMaximum(), EntitlementEx.Source.PACKAGE));
        }
        return values;
    }

    /** Until a clinic has chosen a package, or its trial is over. A plan agreed for one clinic counts from the start. */
    static boolean isTrying(ClinicSubscription subscription) {
        SubscriptionPlanVersion version = subscription.getPlanVersion();
        return (
            version == null ||
            (subscription.getStatus() == SubscriptionStatus.TRIALING && Boolean.TRUE.equals(version.getPlan().getIsPublic()))
        );
    }

    /** Features that the clinic uses more of than this version allows. */
    public List<PlanFeature> over(Long clinicId, SubscriptionPlanVersion version) {
        return over(clinicId, version, 0);
    }

    List<PlanFeature> over(Long clinicId, SubscriptionPlanVersion version, long moreDoctors) {
        return with(clinicId, version)
            .values()
            .stream()
            .filter(e -> PlanFeaturesEx.isCounted(e.feature()))
            .filter(e -> !e.covers(inUse(clinicId, e.feature()) + (e.feature() == PlanFeature.DOCTORS ? moreDoctors : 0)))
            .map(EntitlementEx::feature)
            .toList();
    }

    /** How many the clinic has of a counted feature. */
    public long inUse(Long clinicId, PlanFeature feature) {
        return switch (feature) {
            case DOCTORS -> members.countActiveDoctors(clinicId);
            // A clinic is one place until branches are built.
            case BRANCHES -> 1;
            default -> 0;
        };
    }

    /** The packages a clinic can choose from, cheapest first. */
    public List<SubscriptionPlanVersion> onSale() {
        return versions.findOnSale(clock.today()).stream().sorted(Comparator.comparing(SubscriptionRulesEx::monthlyPrice)).toList();
    }

    /** The cheapest package that has room for the clinic as it is now. */
    public Optional<SubscriptionPlanVersion> suggest(Long clinicId) {
        return onSale()
            .stream()
            .filter(v -> over(clinicId, v).isEmpty())
            .findFirst();
    }

    /** The feature's name travels in the error's {@code params}. */
    static BadRequestAlertException notInPackage(PlanFeature feature) {
        return new BadRequestAlertException("The clinic's package doesn't include this", feature.name(), "notinpackage");
    }

    private Map<PlanFeature, EntitlementEx> forClinic(Long clinicId, Map<PlanFeature, EntitlementEx> base) {
        Map<PlanFeature, EntitlementEx> values = new EnumMap<>(base);
        for (EntitlementOverride o : overrides.findValid(clinicId, clock.today())) {
            boolean enabled = Boolean.TRUE.equals(o.getEnabled());
            values.put(o.getFeature(), new EntitlementEx(o.getFeature(), enabled, o.getMaximum(), EntitlementEx.Source.EXCEPTION));
        }
        for (PlanFeature feature : switches.offFor(clinicId)) {
            values.put(feature, new EntitlementEx(feature, false, null, EntitlementEx.Source.SWITCHED_OFF));
        }
        return values;
    }

    private static Map<PlanFeature, EntitlementEx> none() {
        Map<PlanFeature, EntitlementEx> values = new EnumMap<>(PlanFeature.class);
        for (PlanFeature feature : PlanFeature.values()) {
            values.put(feature, new EntitlementEx(feature, false, null, EntitlementEx.Source.PACKAGE));
        }
        return values;
    }
}

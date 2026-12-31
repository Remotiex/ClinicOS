package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.PlanEntitlement;
import com.remotiex.clinicos.domain.SubscriptionPlan;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.PlanEntitlementRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanVersionRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanVersionRepositoryEx.VersionUse;
import com.remotiex.clinicos.security.SecurityUtils;
import com.remotiex.clinicos.service.ex.dto.PackageDtoEx;
import com.remotiex.clinicos.service.ex.dto.PackageDtoEx.Status;
import com.remotiex.clinicos.service.ex.dto.PackageMoveDtoEx;
import com.remotiex.clinicos.service.ex.dto.PackageMoveDtoEx.Waiting;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.MoveClinicsVM;
import com.remotiex.clinicos.web.rest.ex.vm.NewPackageVM;
import com.remotiex.clinicos.web.rest.ex.vm.PackageDraftVM;
import com.remotiex.clinicos.web.rest.ex.vm.PackageSaleVM;
import com.remotiex.clinicos.web.rest.ex.vm.PublishPackageVM;
import com.remotiex.clinicos.web.rest.ex.vm.SupportPlanVM;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The packages ClinicOS sells. A version that was published never changes: an edit is a draft, and publishing it makes the next
 * version. Clinics keep the version they have until they are moved.
 *
 * <p>Guarded by {@code SecurityConfigurationEx}. Every change lands in the audit log.
 */
@Service
@Transactional
public class PackageServiceEx {

    private static final String ENTITY_NAME = "package";
    private static final String PLAN = "SubscriptionPlan";
    private static final BigDecimal MONTHS_IN_YEAR = new BigDecimal("12");

    private final SubscriptionPlanRepositoryEx plans;
    private final SubscriptionPlanVersionRepositoryEx versions;
    private final PlanEntitlementRepositoryEx values;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final EntitlementServiceEx entitlements;
    private final SubscriptionServiceEx service;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;

    public PackageServiceEx(
        SubscriptionPlanRepositoryEx plans,
        SubscriptionPlanVersionRepositoryEx versions,
        PlanEntitlementRepositoryEx values,
        ClinicSubscriptionRepositoryEx subscriptions,
        EntitlementServiceEx entitlements,
        SubscriptionServiceEx service,
        AuditLogRecorderEx audit,
        ClinicClockEx clock
    ) {
        this.plans = plans;
        this.versions = versions;
        this.values = values;
        this.subscriptions = subscriptions;
        this.entitlements = entitlements;
        this.service = service;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PackageDtoEx> list() {
        Map<Long, List<SubscriptionPlanVersion>> byPlan = versions
            .findPublic()
            .stream()
            .collect(Collectors.groupingBy(v -> v.getPlan().getId()));
        List<Long> ids = byPlan.values().stream().flatMap(List::stream).map(SubscriptionPlanVersion::getId).toList();
        Map<Long, List<PlanEntitlement>> included = values
            .findByPlanVersion_IdIn(ids)
            .stream()
            .collect(Collectors.groupingBy(e -> e.getPlanVersion().getId()));
        Map<Long, VersionUse> use = versions.use().stream().collect(Collectors.toMap(VersionUse::getVersionId, Function.identity()));
        return plans
            .findByIsPublicTrueOrderByIdAsc()
            .stream()
            .map(plan -> toDto(plan, byPlan.getOrDefault(plan.getId(), List.of()), included, use))
            .toList();
    }

    @Transactional(readOnly = true)
    public PackageDtoEx get(Long planId) {
        return list()
            .stream()
            .filter(p -> p.id().equals(planId))
            .findFirst()
            .orElseThrow(PackageServiceEx::notFound);
    }

    /** Nobody can choose it before its first draft is published. */
    public PackageDtoEx create(NewPackageVM vm) {
        if (plans.existsByCode(vm.code())) {
            throw refuse("There is already a package with this code", "codeexists");
        }
        SubscriptionPlan plan = plans.save(new SubscriptionPlan().code(vm.code()).isPublic(true).onSale(true));
        audit.record(null, null, PLAN, plan.getId(), "CREATE", null, "code=" + vm.code());
        return saveDraft(plan.getId(), vm.draft());
    }

    public PackageDtoEx saveDraft(Long planId, PackageDraftVM vm) {
        SubscriptionPlan plan = lock(planId);
        List<SubscriptionPlanVersion> all = versions.findByPlan_IdOrderByVersionNoDesc(planId);
        SubscriptionPlanVersion newest = all.isEmpty() ? null : all.getFirst();
        if (newest != null && status(newest, all) == Status.SCHEDULED) {
            throw refuse("The next version is already published for a later day", "versionscheduled");
        }
        SubscriptionPlanVersion draft = newest != null && newest.getOnSaleFrom() == null ? newest : null;
        if (!Objects.equals(vm.revision(), draft == null ? null : draft.getRevision())) {
            throw changed(draft);
        }
        String before = draft == null ? null : describe(draft);
        if (draft == null) {
            draft = new SubscriptionPlanVersion()
                .plan(plan)
                .versionNo(newest == null ? 1 : newest.getVersionNo() + 1)
                .revision(0);
        }
        draft
            .nameAr(vm.nameAr().trim())
            .nameEn(vm.nameEn().trim())
            .billingInterval(vm.billingInterval())
            .price(vm.price())
            .revision(draft.getRevision() + 1)
            .updatedAt(Instant.now())
            .updatedBy(login());
        versions.saveAndFlush(draft);
        saveValues(draft, vm.values());
        audit.record(null, null, PLAN, planId, "SAVE_DRAFT", before, describe(draft));
        return get(planId);
    }

    public PackageDtoEx deleteDraft(Long planId, Integer revision) {
        lock(planId);
        SubscriptionPlanVersion draft = draft(planId, revision);
        String before = describe(draft);
        values.deleteAll(values.findByPlanVersion_IdIn(List.of(draft.getId())));
        versions.delete(draft);
        versions.flush();
        audit.record(null, null, PLAN, planId, "DELETE_DRAFT", before, null);
        return get(planId);
    }

    public PackageDtoEx publish(Long planId, PublishPackageVM vm) {
        lock(planId);
        SubscriptionPlanVersion draft = draft(planId, vm.revision());
        LocalDate today = clock.today();
        LocalDate from = vm.from() == null ? today : vm.from();
        if (from.isBefore(today)) {
            throw refuse("The day must be today or later", "invalidday");
        }
        versions.saveAndFlush(draft.onSaleFrom(from).publishedAt(Instant.now()).publishedBy(login()));
        audit.record(null, null, PLAN, planId, "PUBLISH", null, describe(draft) + ";from=" + from);
        return get(planId);
    }

    /** A version whose day hasn't come yet becomes a draft again. */
    public PackageDtoEx withdraw(Long planId) {
        lock(planId);
        List<SubscriptionPlanVersion> all = versions.findByPlan_IdOrderByVersionNoDesc(planId);
        SubscriptionPlanVersion next = all
            .stream()
            .filter(v -> status(v, all) == Status.SCHEDULED)
            .findFirst()
            .orElseThrow(() -> refuse("No version is waiting for its day", "notscheduled"));
        String before = describe(next) + ";from=" + next.getOnSaleFrom();
        versions.saveAndFlush(
            next
                .onSaleFrom(null)
                .publishedAt(null)
                .publishedBy(null)
                .revision(next.getRevision() + 1)
                .updatedAt(Instant.now())
                .updatedBy(login())
        );
        audit.record(null, null, PLAN, planId, "WITHDRAW", before, null);
        return get(planId);
    }

    /** Clinics that have the package keep it, whether we still sell it or not. */
    public PackageDtoEx setOnSale(Long planId, PackageSaleVM vm) {
        SubscriptionPlan plan = lock(planId);
        if (Boolean.TRUE.equals(plan.getOnSale()) != vm.onSale()) {
            if (
                !vm.onSale() &&
                entitlements
                    .onSale()
                    .stream()
                    .allMatch(v -> v.getPlan().getId().equals(planId))
            ) {
                throw refuse("New clinics need at least one package to choose", "lastpackage");
            }
            plans.saveAndFlush(plan.onSale(vm.onSale()));
            audit.record(
                null,
                null,
                PLAN,
                planId,
                vm.onSale() ? "SELL" : "STOP_SELLING",
                "onSale=" + !vm.onSale(),
                "onSale=" + vm.onSale() + "; reason=" + vm.reason().trim()
            );
        }
        return get(planId);
    }

    /** A plan agreed with one clinic, with every feature. */
    SubscriptionPlanVersion custom(SupportPlanVM.Custom custom) {
        SubscriptionPlan plan = plans.save(
            new SubscriptionPlan()
                .code("CUSTOM-" + UUID.randomUUID().toString().substring(0, 8))
                .isPublic(false)
                .onSale(false)
        );
        Instant now = Instant.now();
        SubscriptionPlanVersion version = versions.saveAndFlush(
            new SubscriptionPlanVersion()
                .plan(plan)
                .versionNo(1)
                .nameAr("باقة خاصة")
                .nameEn("Custom")
                .billingInterval(custom.billingInterval())
                .price(custom.price())
                .onSaleFrom(clock.today())
                .revision(1)
                .updatedAt(now)
                .updatedBy(login())
                .publishedAt(now)
                .publishedBy(login())
        );
        saveValues(
            version,
            EnumSet.allOf(PlanFeature.class)
                .stream()
                .map(f -> new PackageDraftVM.Value(f, true, f == PlanFeature.DOCTORS ? custom.maxDoctors() : null))
                .toList()
        );
        return version;
    }

    // --- Moving clinics ---

    /** Clinics that have an older version of the package than the one on sale. */
    @Transactional(readOnly = true)
    public List<PackageMoveDtoEx> moves(Long planId) {
        SubscriptionPlanVersion to = current(planId);
        return subscriptions
            .findByPlan(planId, to.getId())
            .stream()
            .map(s -> toMove(s, to))
            .toList();
    }

    /** All or none: one that can't be moved means the list was out of date. */
    public List<PackageMoveDtoEx> move(Long planId, MoveClinicsVM vm) {
        SubscriptionPlanVersion to = current(planId);
        if (!to.getId().equals(vm.versionId())) {
            throw refuse("Another version is on sale now", "versionchanged");
        }
        // Always in the same order, so that two admins can't wait for each other's locks.
        for (Long clinicId : vm.clinicIds().stream().sorted().toList()) {
            ClinicSubscription subscription = subscriptions.findOneByClinic_Id(clinicId).orElseThrow(PackageServiceEx::notFound);
            String before =
                subscription.getPlanVersion() == null ? null : "plan=" + SubscriptionServiceEx.code(subscription.getPlanVersion());
            SubscriptionServiceEx.Move move = service.move(clinicId, to);
            audit.record(
                subscription.getClinic(),
                null,
                "ClinicSubscription",
                subscription.getId(),
                "MOVE",
                before,
                "plan=" + SubscriptionServiceEx.code(to) + ";from=" + move.from() + "; reason=" + vm.reason().trim()
            );
        }
        return moves(planId);
    }

    public List<PackageMoveDtoEx> cancelMove(Long planId, Long clinicId) {
        ClinicSubscription subscription = subscriptions
            .findOneByClinic_Id(clinicId)
            .filter(s -> s.getPlanVersion() != null && s.getPlanVersion().getPlan().getId().equals(planId))
            .orElseThrow(PackageServiceEx::notFound);
        String before = subscription.getNextVersion() == null ? null : "plan=" + SubscriptionServiceEx.code(subscription.getNextVersion());
        service.cancelMove(clinicId);
        audit.record(subscription.getClinic(), null, "ClinicSubscription", subscription.getId(), "CANCEL_MOVE", before, null);
        return moves(planId);
    }

    private PackageMoveDtoEx toMove(ClinicSubscription s, SubscriptionPlanVersion to) {
        SubscriptionPlanVersion next = s.getNextVersion();
        Waiting waiting = next == null ? null : next.getPlan().getId().equals(to.getPlan().getId()) ? Waiting.MOVE : Waiting.OTHER;
        SubscriptionServiceEx.Move move = waiting == null ? service.planMove(s, to) : null;
        return new PackageMoveDtoEx(
            s.getClinic().getId(),
            s.getClinic().getName(),
            s.getStatus(),
            s.getPlanVersion().getVersionNo(),
            s.getAgreedPrice(),
            waiting == Waiting.MOVE ? s.getNextPlanFrom() : move == null ? null : move.from(),
            move != null && move.atOnce(),
            entitlements.over(s.getClinic().getId(), to),
            waiting
        );
    }

    private SubscriptionPlanVersion current(Long planId) {
        List<SubscriptionPlanVersion> all = versions.findByPlan_IdOrderByVersionNoDesc(planId);
        return all
            .stream()
            .filter(v -> Boolean.TRUE.equals(v.getPlan().getIsPublic()) && status(v, all) == Status.CURRENT)
            .findFirst()
            .orElseThrow(PackageServiceEx::notFound);
    }

    // --- Shared ---

    private void saveValues(SubscriptionPlanVersion version, List<PackageDraftVM.Value> wanted) {
        Set<PlanFeature> named = wanted.stream().map(PackageDraftVM.Value::feature).collect(Collectors.toSet());
        if (named.size() != wanted.size() || named.size() != PlanFeature.values().length) {
            throw refuse("Every feature needs one value", "invalidvalues");
        }
        Map<PlanFeature, PlanEntitlement> saved = values
            .findByPlanVersion_IdIn(List.of(version.getId()))
            .stream()
            .collect(Collectors.toMap(PlanEntitlement::getFeature, Function.identity()));
        for (PackageDraftVM.Value value : wanted) {
            // Without a number there is no package: one doctor in one place is the least a clinic can be.
            if (PlanFeaturesEx.isCounted(value.feature()) ? !value.enabled() : value.maximum() != null) {
                throw refuse("This value doesn't fit the feature", "invalidvalues");
            }
            PlanEntitlement entitlement = saved.getOrDefault(
                value.feature(),
                new PlanEntitlement().planVersion(version).feature(value.feature())
            );
            values.save(entitlement.enabled(value.enabled()).maximum(value.maximum()));
        }
        values.flush();
    }

    private SubscriptionPlanVersion draft(Long planId, Integer revision) {
        SubscriptionPlanVersion draft = versions
            .findByPlan_IdOrderByVersionNoDesc(planId)
            .stream()
            .filter(v -> v.getOnSaleFrom() == null)
            .findFirst()
            .orElseThrow(() -> changed(null));
        if (!draft.getRevision().equals(revision)) {
            throw changed(draft);
        }
        return draft;
    }

    private Status status(SubscriptionPlanVersion version, List<SubscriptionPlanVersion> all) {
        LocalDate today = clock.today();
        if (version.getOnSaleFrom() == null) {
            return Status.DRAFT;
        }
        if (version.getOnSaleFrom().isAfter(today)) {
            return Status.SCHEDULED;
        }
        boolean newest = all
            .stream()
            .filter(v -> v.getOnSaleFrom() != null && !v.getOnSaleFrom().isAfter(today))
            .noneMatch(v -> v.getVersionNo() > version.getVersionNo());
        return newest ? Status.CURRENT : Status.OLD;
    }

    private PackageDtoEx toDto(
        SubscriptionPlan plan,
        List<SubscriptionPlanVersion> all,
        Map<Long, List<PlanEntitlement>> included,
        Map<Long, VersionUse> use
    ) {
        List<PackageDtoEx.Version> shown = all
            .stream()
            .sorted(Comparator.comparing(SubscriptionPlanVersion::getVersionNo).reversed())
            .map(v ->
                new PackageDtoEx.Version(
                    v.getId(),
                    v.getVersionNo(),
                    status(v, all),
                    v.getNameAr(),
                    v.getNameEn(),
                    v.getBillingInterval(),
                    v.getPrice(),
                    v.getOnSaleFrom(),
                    v.getRevision(),
                    v.getUpdatedAt(),
                    v.getUpdatedBy(),
                    v.getPublishedAt(),
                    v.getPublishedBy(),
                    use.containsKey(v.getId()) ? use.get(v.getId()).getClinics() : 0,
                    toValues(included.getOrDefault(v.getId(), List.of()))
                )
            )
            .toList();
        BigDecimal annual = all
            .stream()
            .filter(v -> use.containsKey(v.getId()))
            .map(v -> use.get(v.getId()).getAnnualRevenue())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PackageDtoEx(
            plan.getId(),
            plan.getCode(),
            Boolean.TRUE.equals(plan.getOnSale()),
            shown.stream().mapToLong(PackageDtoEx.Version::clinics).sum(),
            annual.divide(MONTHS_IN_YEAR, 2, RoundingMode.HALF_UP),
            shown
        );
    }

    /** In the catalogue's order. A feature added after the version was published is off in it. */
    private static List<PackageDtoEx.Value> toValues(List<PlanEntitlement> included) {
        Map<PlanFeature, PlanEntitlement> byFeature = included
            .stream()
            .collect(Collectors.toMap(PlanEntitlement::getFeature, Function.identity()));
        return EnumSet.allOf(PlanFeature.class)
            .stream()
            .map(f -> {
                PlanEntitlement e = byFeature.get(f);
                return new PackageDtoEx.Value(
                    f,
                    PlanFeaturesEx.isCounted(f),
                    PlanFeaturesEx.isBuilt(f),
                    e != null && Boolean.TRUE.equals(e.getEnabled()),
                    e == null ? null : e.getMaximum()
                );
            })
            .toList();
    }

    private String describe(SubscriptionPlanVersion v) {
        String included = values
            .findByPlanVersion_IdIn(List.of(v.getId()))
            .stream()
            .sorted(Comparator.comparing(PlanEntitlement::getFeature))
            .map(e -> e.getFeature() + "=" + FeatureServiceEx.describe(e.getFeature(), e.getEnabled(), e.getMaximum()))
            .collect(Collectors.joining(";"));
        return (
            SubscriptionServiceEx.code(v) +
            ";nameEn=" +
            v.getNameEn() +
            ";nameAr=" +
            v.getNameAr() +
            ";price=" +
            v.getPrice().toPlainString() +
            ";interval=" +
            v.getBillingInterval() +
            ";" +
            included
        );
    }

    private SubscriptionPlan lock(Long planId) {
        return plans.lockPublic(planId).orElseThrow(PackageServiceEx::notFound);
    }

    /** Whoever saved last travels in the error's {@code params}. */
    private static BadRequestAlertException changed(SubscriptionPlanVersion draft) {
        return new BadRequestAlertException("The draft has changed", draft == null ? "" : draft.getUpdatedBy(), "draftchanged");
    }

    private static String login() {
        return SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Package not found");
    }

    private static BadRequestAlertException refuse(String message, String key) {
        return new BadRequestAlertException(message, ENTITY_NAME, key);
    }
}

package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.EntitlementOverride;
import com.remotiex.clinicos.domain.PaymobAttempt;
import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.SubscriptionPayment;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.EntitlementOverrideRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymobAttemptRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionCardRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionEventRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionInvoiceRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPaymentRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminSubscriptionDtoEx;
import com.remotiex.clinicos.service.ex.dto.PaymobAttemptDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionCardDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionInvoiceDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionPlanDtoEx;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Reads subscriptions. Callers check who may see them. */
@Service
@Transactional(readOnly = true)
public class SubscriptionQueryServiceEx {

    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final EntitlementServiceEx entitlements;
    private final EntitlementOverrideRepositoryEx overrides;
    private final SubscriptionInvoiceRepositoryEx invoices;
    private final SubscriptionPaymentRepositoryEx payments;
    private final SubscriptionEventRepositoryEx events;
    private final PaymobAttemptRepositoryEx attempts;
    private final SubscriptionCardRepositoryEx cards;
    private final PaymobPropertiesEx paymob;
    private final ClinicClockEx clock;

    public SubscriptionQueryServiceEx(
        ClinicSubscriptionRepositoryEx subscriptions,
        EntitlementServiceEx entitlements,
        EntitlementOverrideRepositoryEx overrides,
        SubscriptionInvoiceRepositoryEx invoices,
        SubscriptionPaymentRepositoryEx payments,
        SubscriptionEventRepositoryEx events,
        PaymobAttemptRepositoryEx attempts,
        SubscriptionCardRepositoryEx cards,
        PaymobPropertiesEx paymob,
        ClinicClockEx clock
    ) {
        this.subscriptions = subscriptions;
        this.entitlements = entitlements;
        this.overrides = overrides;
        this.invoices = invoices;
        this.payments = payments;
        this.events = events;
        this.attempts = attempts;
        this.cards = cards;
        this.paymob = paymob;
        this.clock = clock;
    }

    public SubscriptionDtoEx forOwner(Long clinicId) {
        // Voided invoices were replaced or no longer apply: noise for an owner.
        return toDto(
            find(clinicId),
            allInvoices(clinicId)
                .stream()
                .filter(i -> i.status() != SubscriptionInvoiceStatus.VOIDED)
                .toList()
        );
    }

    public AdminSubscriptionDtoEx forTeam(Long clinicId) {
        ClinicSubscription subscription = find(clinicId);
        List<SubscriptionInvoiceDtoEx> all = allInvoices(clinicId);
        return new AdminSubscriptionDtoEx(
            toDto(subscription, all),
            all.stream().noneMatch(i -> i.status() == SubscriptionInvoiceStatus.PAID),
            events
                .findTop50BySubscription_IdOrderByIdDesc(subscription.getId())
                .stream()
                .map(e -> new AdminSubscriptionDtoEx.Event(e.getId(), e.getType(), e.getDetail(), e.getAt(), e.getActorLogin()))
                .toList(),
            attempts
                .findTop30BySubscription_IdOrderByIdDesc(subscription.getId())
                .stream()
                .map(SubscriptionQueryServiceEx::toPayment)
                .toList(),
            features(subscription)
        );
    }

    /** Once something is paid for or given for free, a change of plan goes through the ClinicOS team. */
    static boolean ownerMayChangePlan(ClinicSubscription subscription) {
        return subscription.getStatus() != SubscriptionStatus.ACTIVE && subscription.getStatus() != SubscriptionStatus.COMPED;
    }

    private SubscriptionDtoEx toDto(ClinicSubscription s, List<SubscriptionInvoiceDtoEx> shown) {
        Long clinicId = s.getClinic().getId();
        List<SubscriptionPlanVersion> onSale = entitlements.onSale();
        List<Long> fitting = onSale
            .stream()
            .filter(v -> entitlements.over(clinicId, v).isEmpty())
            .map(SubscriptionPlanVersion::getId)
            .toList();
        Long wanted = onSale
            .stream()
            .filter(v -> s.getWantedPlan() != null && v.getPlan().getId().equals(s.getWantedPlan().getId()))
            .map(SubscriptionPlanVersion::getId)
            .findFirst()
            .orElse(null);
        return new SubscriptionDtoEx(
            s.getStatus(),
            s.getPlanVersion() != null ? toDto(s.getPlanVersion()) : null,
            s.getAgreedPrice(),
            s.getCoveredUntil(),
            Math.max(0, ChronoUnit.DAYS.between(clock.today(), s.getCoveredUntil())),
            s.getStatus() == SubscriptionStatus.PAST_DUE ? s.getCoveredUntil().plusDays(s.getGraceDays()) : null,
            Boolean.TRUE.equals(s.getCancelAtPeriodEnd()),
            s.getNextVersion() != null ? toDto(s.getNextVersion()) : null,
            s.getNextPlanFrom(),
            entitlements.inUse(clinicId, PlanFeature.DOCTORS),
            ownerMayChangePlan(s),
            onSale.stream().map(this::toDto).toList(),
            fitting,
            fitting.isEmpty() ? null : fitting.getFirst(),
            wanted,
            shown,
            paymob.enabled(),
            cards
                .findBySubscription_IdAndRemovedAtIsNullOrderByIsDefaultDescIdDesc(s.getId())
                .stream()
                .map(c -> new SubscriptionCardDtoEx(c.getId(), c.getLastFour(), c.getBrand(), Boolean.TRUE.equals(c.getIsDefault())))
                .toList(),
            attempts.findFirstBySubscription_IdOrderByIdDesc(s.getId()).map(SubscriptionQueryServiceEx::toDto).orElse(null)
        );
    }

    private static PaymobAttemptDtoEx toDto(PaymobAttempt a) {
        Long invoiceId = a.getInvoice() != null ? a.getInvoice().getId() : null;
        boolean cardSaved = a.getPurpose() == PaymobPurpose.SAVE_CARD && a.getCard() != null;
        return new PaymobAttemptDtoEx(a.getId(), a.getPurpose(), a.getStatus(), invoiceId, a.getStartedAt(), cardSaved);
    }

    private static AdminSubscriptionDtoEx.OnlinePayment toPayment(PaymobAttempt a) {
        return new AdminSubscriptionDtoEx.OnlinePayment(
            a.getId(),
            a.getPurpose(),
            a.getStatus(),
            a.getAmount(),
            a.getInvoice() != null ? SubscriptionServiceEx.number(a.getInvoice()) : null,
            a.getCard() != null ? a.getCard().getLastFour() : null,
            a.getPaymobTransactionId(),
            a.getReference(),
            a.getError(),
            a.getStartedAt(),
            Boolean.TRUE.equals(a.getNeedsRefund()),
            PaymobServiceEx.unconfirmed(a)
        );
    }

    private List<SubscriptionInvoiceDtoEx> allInvoices(Long clinicId) {
        Long id = find(clinicId).getId();
        Map<Long, SubscriptionPayment> paid = payments
            .findByInvoice_Subscription_Id(id)
            .stream()
            .collect(Collectors.toMap(p -> p.getInvoice().getId(), Function.identity()));
        return invoices
            .findBySubscription_IdOrderByIdDesc(id)
            .stream()
            .map(i -> toDto(i, paid.get(i.getId())))
            .toList();
    }

    private SubscriptionInvoiceDtoEx toDto(SubscriptionInvoice i, SubscriptionPayment payment) {
        return new SubscriptionInvoiceDtoEx(
            i.getId(),
            SubscriptionServiceEx.number(i),
            i.getKind(),
            i.getStatus(),
            toDto(i.getPlanVersion()),
            i.getPeriodStart(),
            i.getPeriodEnd().minusDays(1),
            i.getNetAmount(),
            i.getVatRate(),
            i.getVatAmount(),
            i.getTotalAmount(),
            i.getIssuedAt(),
            payment != null ? payment.getRecordedAt() : null,
            payment != null ? payment.getMethod() : null,
            payment != null ? payment.getReference() : null
        );
    }

    private SubscriptionPlanDtoEx toDto(SubscriptionPlanVersion v) {
        return new SubscriptionPlanDtoEx(
            v.getId(),
            v.getPlan().getCode(),
            v.getNameAr(),
            v.getNameEn(),
            v.getBillingInterval(),
            v.getPrice(),
            v.getPrice().add(SubscriptionRulesEx.vat(v.getPrice())),
            entitlements.of(v).get(PlanFeature.DOCTORS).maximum()
        );
    }

    private List<AdminSubscriptionDtoEx.Feature> features(ClinicSubscription subscription) {
        Long clinicId = subscription.getClinic().getId();
        Map<PlanFeature, AdminSubscriptionDtoEx.Exception> exceptions = overrides
            .findValid(clinicId, clock.today())
            .stream()
            .collect(
                Collectors.toMap(EntitlementOverride::getFeature, o ->
                    new AdminSubscriptionDtoEx.Exception(o.getId(), o.getLastDay(), o.getReason(), o.getCreatedBy())
                )
            );
        return entitlements
            .of(subscription)
            .values()
            .stream()
            .map(e ->
                new AdminSubscriptionDtoEx.Feature(
                    e.feature(),
                    PlanFeaturesEx.isCounted(e.feature()),
                    PlanFeaturesEx.isBuilt(e.feature()),
                    e.enabled(),
                    e.maximum(),
                    PlanFeaturesEx.isCounted(e.feature()) ? entitlements.inUse(clinicId, e.feature()) : null,
                    e.source(),
                    exceptions.get(e.feature())
                )
            )
            .toList();
    }

    private ClinicSubscription find(Long clinicId) {
        return subscriptions
            .findOneByClinic_Id(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This clinic has no subscription"));
    }
}

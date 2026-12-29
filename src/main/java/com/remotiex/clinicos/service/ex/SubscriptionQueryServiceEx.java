package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.SubscriptionPayment;
import com.remotiex.clinicos.domain.SubscriptionPlan;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionEventRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionInvoiceRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPaymentRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminSubscriptionDtoEx;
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
    private final SubscriptionPlanRepositoryEx plans;
    private final SubscriptionInvoiceRepositoryEx invoices;
    private final SubscriptionPaymentRepositoryEx payments;
    private final SubscriptionEventRepositoryEx events;
    private final ClinicMemberRepositoryEx members;
    private final ClinicClockEx clock;

    public SubscriptionQueryServiceEx(
        ClinicSubscriptionRepositoryEx subscriptions,
        SubscriptionPlanRepositoryEx plans,
        SubscriptionInvoiceRepositoryEx invoices,
        SubscriptionPaymentRepositoryEx payments,
        SubscriptionEventRepositoryEx events,
        ClinicMemberRepositoryEx members,
        ClinicClockEx clock
    ) {
        this.subscriptions = subscriptions;
        this.plans = plans;
        this.invoices = invoices;
        this.payments = payments;
        this.events = events;
        this.members = members;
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
                .toList()
        );
    }

    /** Once something is paid for or given for free, a change of plan goes through the ClinicOS team. */
    static boolean ownerMayChangePlan(ClinicSubscription subscription) {
        return subscription.getStatus() != SubscriptionStatus.ACTIVE && subscription.getStatus() != SubscriptionStatus.COMPED;
    }

    private SubscriptionDtoEx toDto(ClinicSubscription s, List<SubscriptionInvoiceDtoEx> shown) {
        Long clinicId = s.getClinic().getId();
        return new SubscriptionDtoEx(
            s.getStatus(),
            toDto(s.getPlan()),
            s.getAgreedPrice(),
            s.getCoveredUntil(),
            Math.max(0, ChronoUnit.DAYS.between(clock.today(), s.getCoveredUntil())),
            s.getStatus() == SubscriptionStatus.PAST_DUE ? s.getCoveredUntil().plusDays(SubscriptionRulesEx.GRACE_DAYS) : null,
            Boolean.TRUE.equals(s.getCancelAtPeriodEnd()),
            s.getNextPlan() != null ? toDto(s.getNextPlan()) : null,
            s.getNextPlanFrom(),
            members.countByClinic_IdAndRoleAndStatus(clinicId, MemberRole.DOCTOR, MemberStatus.ACTIVE),
            members.countByClinic_IdAndRoleAndStatus(clinicId, MemberRole.RECEPTIONIST, MemberStatus.ACTIVE),
            ownerMayChangePlan(s),
            plans.findByIsPublicTrueOrderByPriceAsc().stream().map(SubscriptionQueryServiceEx::toDto).toList(),
            shown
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

    private static SubscriptionInvoiceDtoEx toDto(SubscriptionInvoice i, SubscriptionPayment payment) {
        return new SubscriptionInvoiceDtoEx(
            i.getId(),
            SubscriptionServiceEx.number(i),
            i.getKind(),
            i.getStatus(),
            toDto(i.getPlan()),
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

    private static SubscriptionPlanDtoEx toDto(SubscriptionPlan p) {
        return new SubscriptionPlanDtoEx(
            p.getId(),
            p.getCode(),
            p.getNameAr(),
            p.getNameEn(),
            p.getBillingInterval(),
            p.getPrice(),
            p.getPrice().add(SubscriptionRulesEx.vat(p.getPrice())),
            p.getMaxDoctors(),
            p.getMaxReceptionists()
        );
    }

    private ClinicSubscription find(Long clinicId) {
        return subscriptions
            .findOneByClinic_Id(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This clinic has no subscription"));
    }
}

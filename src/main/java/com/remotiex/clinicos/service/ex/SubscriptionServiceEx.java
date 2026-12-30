package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.ACTIVE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.COMPED;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.PAST_DUE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.READ_ONLY;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.TRIALING;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.SubscriptionEvent;
import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.SubscriptionPayment;
import com.remotiex.clinicos.domain.SubscriptionPlan;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionEventType;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceKind;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionCardRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionEventRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionInvoiceRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPaymentRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionPlanRepositoryEx;
import com.remotiex.clinicos.security.SecurityUtils;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * A clinic's subscription to ClinicOS: what it pays us, never what its patients pay it. Nothing here touches the
 * clinic's ledger.
 *
 * <pre>
 * TRIALING, ACTIVE, COMPED --cover ends unpaid--> PAST_DUE --grace ends--> READ_ONLY
 * any status --renewal invoice paid--> ACTIVE
 * </pre>
 *
 * {@code ReadOnlyInterceptorEx} refuses changes to a READ_ONLY clinic. Callers check who may do this; every change locks
 * the subscription first, then brings it up to date with {@link #advance}.
 */
@Service
@Transactional
public class SubscriptionServiceEx {

    static final int MAX_TRIAL_DAYS = 90;

    private static final String ENTITY_NAME = "subscription";

    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final SubscriptionPlanRepositoryEx plans;
    private final SubscriptionInvoiceRepositoryEx invoices;
    private final SubscriptionPaymentRepositoryEx payments;
    private final SubscriptionEventRepositoryEx events;
    private final SubscriptionCardRepositoryEx cards;
    private final ClinicMemberRepositoryEx members;
    private final TeamNotifierEx team;
    private final ClinicClockEx clock;

    public SubscriptionServiceEx(
        ClinicSubscriptionRepositoryEx subscriptions,
        SubscriptionPlanRepositoryEx plans,
        SubscriptionInvoiceRepositoryEx invoices,
        SubscriptionPaymentRepositoryEx payments,
        SubscriptionEventRepositoryEx events,
        SubscriptionCardRepositoryEx cards,
        ClinicMemberRepositoryEx members,
        TeamNotifierEx team,
        ClinicClockEx clock
    ) {
        this.subscriptions = subscriptions;
        this.plans = plans;
        this.invoices = invoices;
        this.payments = payments;
        this.events = events;
        this.cards = cards;
        this.members = members;
        this.team = team;
        this.clock = clock;
    }

    /**
     * Called when a clinic is created. An owner gets one trial, on their first clinic. A further clinic starts with
     * an unpaid invoice, on the same plan as the last one so that its staff can be copied over.
     */
    public void start(Clinic clinic, UserProfile owner) {
        List<ClinicSubscription> others = subscriptions.findByMember(owner.getId(), MemberRole.OWNER);
        List<SubscriptionPlan> choices = plans.findByIsPublicTrueOrderByPriceAsc();
        SubscriptionPlan plan = choices.getFirst();
        if (!others.isEmpty()) {
            SubscriptionPlan last = others.getFirst().getPlan();
            // A custom plan was agreed for one clinic only.
            plan = Boolean.TRUE.equals(last.getIsPublic()) ? last : choices.getLast();
        }
        boolean trial = others.isEmpty();
        ClinicSubscription subscription = new ClinicSubscription()
            .clinic(clinic)
            .status(trial ? TRIALING : PAST_DUE)
            .cancelAtPeriodEnd(false)
            .annualRevenue(BigDecimal.ZERO);
        usePlan(subscription, plan);
        coverUntil(subscription, clock.today().plusDays(trial ? SubscriptionRulesEx.TRIAL_DAYS : 0));
        subscriptions.save(subscription);
        event(subscription, SubscriptionEventType.STARTED, plan.getCode());
        team.clinicSignedUp(subscription);
        advance(subscription);
    }

    /** Refuses one more active member with this role when the clinic's plan has no room for them. */
    public void requireRoomFor(Long clinicId, MemberRole role) {
        requireRoom(clinicId, role == MemberRole.DOCTOR ? 1 : 0, role == MemberRole.RECEPTIONIST ? 1 : 0);
    }

    /** Refuses staff that the clinic's plan has no room for. */
    public void requireRoom(Long clinicId, long moreDoctors, long moreReceptionists) {
        subscriptions.lockByClinic(clinicId).ifPresent(subscription -> {
            long doctors = active(clinicId, MemberRole.DOCTOR) + moreDoctors;
            long receptionists = active(clinicId, MemberRole.RECEPTIONIST) + moreReceptionists;
            // A smaller plan that is about to start counts already, or the staff wouldn't fit when it does.
            SubscriptionPlan next = subscription.getNextPlan();
            if (
                !SubscriptionRulesEx.fits(subscription.getPlan(), doctors, receptionists) ||
                (next != null && !SubscriptionRulesEx.fits(next, doctors, receptionists))
            ) {
                throw refuse("The clinic's plan has no room for more staff", "planlimit");
            }
        });
    }

    /** Brings one clinic up to date. Safe to repeat. */
    public void advance(Long clinicId) {
        locked(clinicId);
    }

    /** The invoice for the next period, before the job would issue it. */
    public SubscriptionInvoice issueNextInvoice(Long clinicId) {
        ClinicSubscription subscription = locked(clinicId);
        if (Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd())) {
            throw refuse("The subscription is cancelled", "subscriptioncancelled");
        }
        if (open(subscription, SubscriptionInvoiceKind.RENEWAL).isPresent()) {
            throw refuse("There is already an unpaid invoice", "invoiceopen");
        }
        return issueRenewal(subscription);
    }

    public void changePlan(Long clinicId, SubscriptionPlan plan) {
        ClinicSubscription subscription = locked(clinicId);
        boolean samePlan = plan.getId().equals(subscription.getPlan().getId());
        if (samePlan && subscription.getNextPlan() == null) {
            throw refuse("The clinic already has this plan", "sameplan");
        }
        if (!SubscriptionRulesEx.fits(plan, active(clinicId, MemberRole.DOCTOR), active(clinicId, MemberRole.RECEPTIONIST))) {
            throw refuse("The clinic has more staff than this plan allows", "stafftoomany");
        }
        if (subscription.getNextPlan() != null && subscription.getCoveredUntil().isAfter(subscription.getNextPlanFrom())) {
            throw refuse("The next plan is already paid for", "nextplanpaid");
        }
        voidOpen(subscription, SubscriptionInvoiceKind.UPGRADE);
        subscription.nextPlan(null).nextPlanFrom(null);

        boolean sameInterval = plan.getBillingInterval() == subscription.getPlan().getBillingInterval();
        if (samePlan) {
            event(subscription, SubscriptionEventType.PLAN_CHANGED, plan.getCode());
        } else if (subscription.getStatus() != ACTIVE) {
            // Nothing is paid for at the old price.
            usePlan(subscription, plan);
            event(subscription, SubscriptionEventType.PLAN_CHANGED, plan.getCode());
        } else if (sameInterval && plan.getPrice().compareTo(subscription.getAgreedPrice()) >= 0) {
            requestUpgrade(subscription, plan);
        } else {
            subscription.nextPlan(plan).nextPlanFrom(subscription.getCoveredUntil());
            event(subscription, SubscriptionEventType.PLAN_SCHEDULED, plan.getCode() + " " + subscription.getNextPlanFrom());
        }
        reissueRenewal(subscription);
    }

    /** Also brings back the trial of a clinic that never paid. */
    public void extendTrial(Long clinicId, LocalDate until) {
        ClinicSubscription subscription = locked(clinicId);
        boolean trialing = subscription.getStatus() == TRIALING;
        boolean neverPaid = !invoices.existsBySubscription_IdAndStatus(subscription.getId(), SubscriptionInvoiceStatus.PAID);
        if (!trialing && !(neverPaid && (subscription.getStatus() == PAST_DUE || subscription.getStatus() == READ_ONLY))) {
            throw refuse("Only a clinic that has not paid yet can have a trial", "notintrial");
        }
        LocalDate today = clock.today();
        if (until.isAfter(today.plusDays(MAX_TRIAL_DAYS)) || (trialing && !until.isAfter(subscription.getCoveredUntil()))) {
            throw refuse("The date must be later than now, and within " + MAX_TRIAL_DAYS + " days", "invaliddate");
        }
        coverFree(subscription, TRIALING, until, SubscriptionEventType.TRIAL_EXTENDED);
    }

    /** Free until a date. Never shortens what the clinic already has. */
    public void comp(Long clinicId, LocalDate until) {
        ClinicSubscription subscription = locked(clinicId);
        if (subscription.getStatus() != READ_ONLY && !until.isAfter(subscription.getCoveredUntil())) {
            throw refuse("The date must be later than what the clinic already has", "invaliddate");
        }
        coverFree(subscription, COMPED, until, SubscriptionEventType.COMPED);
    }

    /** Access stays until the cover ends. */
    public void cancel(Long clinicId) {
        ClinicSubscription subscription = locked(clinicId);
        if (Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd()) || subscription.getStatus() == READ_ONLY) {
            throw refuse("The subscription has already ended or been cancelled", "subscriptioncancelled");
        }
        subscription.setCancelAtPeriodEnd(true);
        voidOpen(subscription, SubscriptionInvoiceKind.RENEWAL);
        voidOpen(subscription, SubscriptionInvoiceKind.UPGRADE);
        event(subscription, SubscriptionEventType.CANCELLED, subscription.getCoveredUntil().toString());
        advance(subscription);
    }

    public void resume(Long clinicId) {
        ClinicSubscription subscription = locked(clinicId);
        if (!Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd())) {
            throw refuse("The subscription is not cancelled", "notcancelled");
        }
        subscription.setCancelAtPeriodEnd(false);
        event(subscription, SubscriptionEventType.RESUMED, null);
        if (subscription.getStatus() == READ_ONLY) {
            issueRenewal(subscription);
        } else {
            advance(subscription);
        }
    }

    /**
     * Upgrade invoices only. The renewal invoice follows the plan by itself and goes away on cancelling or a free
     * period; voided by hand, it would come back with the next run of the job.
     */
    public SubscriptionInvoice voidInvoice(Long clinicId, Long invoiceId) {
        ClinicSubscription subscription = locked(clinicId);
        SubscriptionInvoice invoice = openInvoice(subscription, invoiceId);
        if (invoice.getKind() == SubscriptionInvoiceKind.RENEWAL) {
            throw refuse("A renewal invoice can't be voided by hand", "renewalinvoice");
        }
        voidInvoice(subscription, invoice);
        return invoice;
    }

    /** Records money that already arrived. The payment, the invoice and the subscription change together. */
    public SubscriptionPayment recordPayment(
        Long clinicId,
        Long invoiceId,
        SubscriptionPaymentMethod method,
        BigDecimal amount,
        String reference
    ) {
        ClinicSubscription subscription = locked(clinicId);
        SubscriptionInvoice invoice = openInvoice(subscription, invoiceId);
        if (amount.compareTo(invoice.getTotalAmount()) != 0) {
            throw refuse("The amount must be the invoice's total", "wrongamount");
        }
        if (method == SubscriptionPaymentMethod.CARD || method == SubscriptionPaymentMethod.WALLET) {
            throw refuse("Paymob reports its own payments", "invalidmethod");
        }
        String trimmed = reference == null || reference.isBlank() ? null : reference.trim();
        if (trimmed == null && method != SubscriptionPaymentMethod.CASH) {
            throw refuse("A transfer needs its reference", "referencerequired");
        }
        return pay(subscription, invoice, method, trimmed);
    }

    /** The subscription, locked and up to date. */
    public ClinicSubscription lock(Long clinicId) {
        return locked(clinicId);
    }

    /** An invoice that can be paid now, or a refusal. Locks the subscription. */
    public SubscriptionInvoice requireOpenInvoice(Long clinicId, Long invoiceId) {
        return openInvoice(locked(clinicId), invoiceId);
    }

    /** The unpaid invoice for the next period, if there is one. Call with the subscription locked. */
    public Optional<SubscriptionInvoice> openRenewal(ClinicSubscription subscription) {
        return open(subscription, SubscriptionInvoiceKind.RENEWAL);
    }

    /** Marks an invoice paid with money that Paymob took. False when it can't be: already paid, or voided meanwhile. */
    public boolean payOnline(Long clinicId, Long invoiceId, SubscriptionPaymentMethod method, String reference) {
        ClinicSubscription subscription = locked(clinicId);
        Optional<SubscriptionInvoice> invoice = invoices
            .findOneByIdAndSubscription_Id(invoiceId, subscription.getId())
            .filter(i -> i.getStatus() == SubscriptionInvoiceStatus.OPEN);
        invoice.ifPresent(i -> pay(subscription, i, method, reference));
        return invoice.isPresent();
    }

    private SubscriptionPayment pay(
        ClinicSubscription subscription,
        SubscriptionInvoice invoice,
        SubscriptionPaymentMethod method,
        String reference
    ) {
        boolean first = !invoices.existsBySubscription_IdAndStatus(subscription.getId(), SubscriptionInvoiceStatus.PAID);
        SubscriptionPayment payment = payments.save(
            new SubscriptionPayment()
                .invoice(invoice)
                .method(method)
                .amount(invoice.getTotalAmount())
                .reference(reference)
                .recordedAt(Instant.now())
                .recordedBy(currentLogin())
        );
        if (invoice.getKind() == SubscriptionInvoiceKind.UPGRADE) {
            settle(subscription, invoice);
            usePlan(subscription, invoice.getPlan());
            event(subscription, SubscriptionEventType.PLAN_CHANGED, invoice.getPlan().getCode());
            reissueRenewal(subscription);
        } else {
            settleRenewal(subscription, invoice);
        }
        team.paid(invoice, payment, first);
        return payment;
    }

    private void settleRenewal(ClinicSubscription subscription, SubscriptionInvoice invoice) {
        if (subscription.getStatus() == READ_ONLY) {
            // The unpaid period has passed, so the clinic pays for the time from now on.
            LocalDate today = clock.today();
            subscription.setBillingDay(today.getDayOfMonth());
            datePeriod(subscription, invoice, today);
        }
        subscription.status(ACTIVE).coveredUntil(invoice.getPeriodEnd());
        settle(subscription, invoice);
        // Its price was for the days covered before this payment.
        open(subscription, SubscriptionInvoiceKind.UPGRADE).ifPresent(upgrade -> {
            voidInvoice(subscription, upgrade);
            requestUpgrade(subscription, upgrade.getPlan());
        });
        advance(subscription);
    }

    private void settle(ClinicSubscription subscription, SubscriptionInvoice invoice) {
        invoices.saveAndFlush(invoice.status(SubscriptionInvoiceStatus.PAID));
        event(subscription, SubscriptionEventType.PAID, describe(invoice));
    }

    // --- The state machine ---

    private void advance(ClinicSubscription subscription) {
        LocalDate today = clock.today();
        if (subscription.getNextPlanFrom() != null && !today.isBefore(subscription.getNextPlanFrom())) {
            usePlan(subscription, subscription.getNextPlan());
            subscription.nextPlan(null).nextPlanFrom(null);
            event(subscription, SubscriptionEventType.PLAN_CHANGED, subscription.getPlan().getCode());
        }
        if (subscription.getStatus() == READ_ONLY) {
            return;
        }
        LocalDate end = subscription.getCoveredUntil();
        boolean ended = !today.isBefore(end);
        if (Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd())) {
            if (ended) {
                moveTo(subscription, READ_ONLY, SubscriptionEventType.READ_ONLY);
            }
            return;
        }
        if (
            !today.isBefore(end.minusDays(SubscriptionRulesEx.INVOICE_LEAD_DAYS)) &&
            open(subscription, SubscriptionInvoiceKind.RENEWAL).isEmpty()
        ) {
            issueRenewal(subscription);
        }
        if (ended && subscription.getStatus() != PAST_DUE) {
            // The days it was priced for are over.
            voidOpen(subscription, SubscriptionInvoiceKind.UPGRADE);
            moveTo(subscription, PAST_DUE, SubscriptionEventType.PAST_DUE);
            if (cards.findBySubscription_IdAndRemovedAtIsNullOrderByIsDefaultDescIdDesc(subscription.getId()).isEmpty()) {
                open(subscription, SubscriptionInvoiceKind.RENEWAL).ifPresent(invoice -> team.unpaidWithoutCard(subscription, invoice));
            }
        }
        if (!today.isBefore(end.plusDays(SubscriptionRulesEx.GRACE_DAYS))) {
            moveTo(subscription, READ_ONLY, SubscriptionEventType.READ_ONLY);
        }
    }

    private void moveTo(ClinicSubscription subscription, SubscriptionStatus status, SubscriptionEventType type) {
        subscription.setStatus(status);
        event(subscription, type, null);
        if (status == READ_ONLY) {
            team.readOnly(subscription);
        }
    }

    private void coverFree(ClinicSubscription subscription, SubscriptionStatus status, LocalDate until, SubscriptionEventType type) {
        if (!until.isAfter(clock.today())) {
            throw refuse("The date must be in the future", "invaliddate");
        }
        voidOpen(subscription, SubscriptionInvoiceKind.RENEWAL);
        voidOpen(subscription, SubscriptionInvoiceKind.UPGRADE);
        subscription.status(status).cancelAtPeriodEnd(false);
        coverUntil(subscription, until);
        event(subscription, type, until.toString());
        advance(subscription);
    }

    private static void coverUntil(ClinicSubscription subscription, LocalDate until) {
        subscription.coveredUntil(until).billingDay(until.getDayOfMonth());
    }

    private static void usePlan(ClinicSubscription subscription, SubscriptionPlan plan) {
        subscription.plan(plan).agreedPrice(plan.getPrice());
    }

    // --- Invoices ---

    private SubscriptionInvoice issueRenewal(ClinicSubscription subscription) {
        LocalDate start = subscription.getStatus() == READ_ONLY ? clock.today() : subscription.getCoveredUntil();
        if (subscription.getStatus() == READ_ONLY) {
            subscription.setBillingDay(start.getDayOfMonth());
        }
        boolean nextPlan = subscription.getNextPlan() != null && !start.isBefore(subscription.getNextPlanFrom());
        SubscriptionPlan plan = nextPlan ? subscription.getNextPlan() : subscription.getPlan();
        SubscriptionInvoice invoice = new SubscriptionInvoice().subscription(subscription).kind(SubscriptionInvoiceKind.RENEWAL).plan(plan);
        datePeriod(subscription, invoice, start);
        return issue(subscription, invoice, nextPlan ? plan.getPrice() : subscription.getAgreedPrice());
    }

    /** The plan or its price changed: an unpaid renewal invoice must say so. */
    private void reissueRenewal(ClinicSubscription subscription) {
        open(subscription, SubscriptionInvoiceKind.RENEWAL).ifPresent(invoice -> {
            voidInvoice(subscription, invoice);
            issueRenewal(subscription);
        });
    }

    private void requestUpgrade(ClinicSubscription subscription, SubscriptionPlan plan) {
        LocalDate today = clock.today();
        BigDecimal price = SubscriptionRulesEx.upgradePrice(
            subscription.getAgreedPrice(),
            plan.getPrice(),
            today,
            subscription.getCoveredUntil(),
            subscription.getBillingDay(),
            plan.getBillingInterval()
        );
        if (price.signum() == 0) {
            usePlan(subscription, plan);
            event(subscription, SubscriptionEventType.PLAN_CHANGED, plan.getCode());
            return;
        }
        SubscriptionInvoice invoice = new SubscriptionInvoice()
            .subscription(subscription)
            .kind(SubscriptionInvoiceKind.UPGRADE)
            .plan(plan)
            .periodStart(today)
            .periodEnd(subscription.getCoveredUntil());
        invoice.setPeriodKey(periodKey(invoice));
        issue(subscription, invoice, price);
    }

    private SubscriptionInvoice issue(ClinicSubscription subscription, SubscriptionInvoice invoice, BigDecimal net) {
        BigDecimal vat = SubscriptionRulesEx.vat(net);
        invoice
            .status(SubscriptionInvoiceStatus.OPEN)
            .netAmount(net)
            .vatRate(SubscriptionRulesEx.VAT_RATE)
            .vatAmount(vat)
            .totalAmount(net.add(vat))
            .issuedAt(Instant.now());
        invoices.saveAndFlush(invoice);
        event(subscription, SubscriptionEventType.INVOICED, describe(invoice));
        return invoice;
    }

    private static void datePeriod(ClinicSubscription subscription, SubscriptionInvoice invoice, LocalDate start) {
        invoice
            .periodStart(start)
            .periodEnd(SubscriptionRulesEx.periodEnd(start, subscription.getBillingDay(), invoice.getPlan().getBillingInterval()));
        invoice.setPeriodKey(periodKey(invoice));
    }

    private static String periodKey(SubscriptionInvoice invoice) {
        return invoice.getSubscription().getId() + ":" + invoice.getKind() + ":" + invoice.getPeriodStart();
    }

    private void voidOpen(ClinicSubscription subscription, SubscriptionInvoiceKind kind) {
        open(subscription, kind).ifPresent(invoice -> voidInvoice(subscription, invoice));
    }

    private void voidInvoice(ClinicSubscription subscription, SubscriptionInvoice invoice) {
        // Flushed at once: a new invoice for the same period is inserted before Hibernate would send this update.
        invoices.saveAndFlush(invoice.status(SubscriptionInvoiceStatus.VOIDED).periodKey(null));
        event(subscription, SubscriptionEventType.INVOICE_VOIDED, describe(invoice));
    }

    private Optional<SubscriptionInvoice> open(ClinicSubscription subscription, SubscriptionInvoiceKind kind) {
        return invoices.findOneBySubscription_IdAndKindAndStatus(subscription.getId(), kind, SubscriptionInvoiceStatus.OPEN);
    }

    private SubscriptionInvoice openInvoice(ClinicSubscription subscription, Long invoiceId) {
        SubscriptionInvoice invoice = invoices
            .findOneByIdAndSubscription_Id(invoiceId, subscription.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
        if (invoice.getStatus() != SubscriptionInvoiceStatus.OPEN) {
            throw refuse("The invoice is already paid or voided", "invoiceclosed");
        }
        return invoice;
    }

    static String number(SubscriptionInvoice invoice) {
        return "SUB-" + invoice.getId();
    }

    private static String describe(SubscriptionInvoice invoice) {
        return number(invoice) + " " + invoice.getPlan().getCode() + " " + invoice.getTotalAmount().toPlainString() + " EGP";
    }

    // --- Shared ---

    /** Locked and up to date, in case the job hasn't run yet today. */
    private ClinicSubscription locked(Long clinicId) {
        ClinicSubscription subscription = subscriptions
            .lockByClinic(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This clinic has no subscription"));
        advance(subscription);
        return subscription;
    }

    private long active(Long clinicId, MemberRole role) {
        return members.countByClinic_IdAndRoleAndStatus(clinicId, role, MemberStatus.ACTIVE);
    }

    /** Call after the change: what the clinic is worth now is worked out and kept here. */
    private void event(ClinicSubscription subscription, SubscriptionEventType type, String detail) {
        subscription.setAnnualRevenue(SubscriptionRulesEx.annualRevenue(subscription));
        events.save(
            new SubscriptionEvent()
                .subscription(subscription)
                .type(type)
                .status(subscription.getStatus())
                .detail(detail)
                .at(Instant.now())
                .actorLogin(currentLogin())
                .annualRevenue(subscription.getAnnualRevenue())
        );
    }

    private static String currentLogin() {
        return SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM);
    }

    private static BadRequestAlertException refuse(String message, String key) {
        return new BadRequestAlertException(message, ENTITY_NAME, key);
    }
}

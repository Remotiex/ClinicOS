package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.DECLINED;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.NOT_SENT;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.PENDING;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.REFUNDED;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.SUCCEEDED;

import com.remotiex.clinicos.domain.*;
import com.remotiex.clinicos.domain.enumeration.*;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymobAttemptRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionCardRepositoryEx;
import com.remotiex.clinicos.service.ex.PaymobClientEx.Intention;
import com.remotiex.clinicos.service.ex.PaymobClientEx.Order;
import com.remotiex.clinicos.service.ex.dto.PaymobCardFormDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import tech.jhipster.config.JHipsterConstants;
import tools.jackson.databind.JsonNode;

/**
 * Clinics paying their ClinicOS subscription through Paymob: on Paymob's page, or with a card they saved.
 *
 * <p>Not transactional as a whole, on purpose: no database lock may be held while Paymob answers. Each request is
 * saved as a {@link PaymobAttempt} first, then sent, then settled by the answer or by Paymob's callback, whichever
 * comes first; the second one changes nothing.
 *
 * <p>A charge without a readable answer stays PENDING and is never repeated: the money may have moved. Paymob's
 * callback settles it, or the ClinicOS team does after looking at Paymob's dashboard.
 */
@Service
public class PaymobServiceEx {

    /** Paymob needs an amount above zero to check a card. The app says so before the owner goes there. */
    static final BigDecimal CARD_CHECK = new BigDecimal("5.00");

    /** Declined charges of one card for one invoice, after which only the owner can try again. */
    static final int MAX_DECLINES = 4;

    static final Duration RETRY_AFTER = Duration.ofHours(24);

    /** Between two charges of one card for one invoice, whoever asks. Also how long a charge may take to be settled. */
    static final Duration MIN_GAP = Duration.ofHours(1);

    private static final Logger LOG = LoggerFactory.getLogger(PaymobServiceEx.class);

    private static final String ENTITY_NAME = "subscription";

    private final PaymobPropertiesEx properties;
    private final PaymobClientEx client;
    private final CardTokenCipherEx cipher;
    private final SubscriptionServiceEx service;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final PaymobAttemptRepositoryEx attempts;
    private final SubscriptionCardRepositoryEx cards;
    private final ClinicMemberRepositoryEx members;
    private final TenantContextEx tenant;
    private final AuditLogRecorderEx audit;
    private final TeamNotifierEx team;
    private final TransactionTemplate transaction;
    private final boolean production;

    public PaymobServiceEx(
        PaymobPropertiesEx properties,
        PaymobClientEx client,
        CardTokenCipherEx cipher,
        SubscriptionServiceEx service,
        ClinicSubscriptionRepositoryEx subscriptions,
        PaymobAttemptRepositoryEx attempts,
        SubscriptionCardRepositoryEx cards,
        ClinicMemberRepositoryEx members,
        TenantContextEx tenant,
        AuditLogRecorderEx audit,
        TeamNotifierEx team,
        TransactionTemplate transaction,
        Environment environment
    ) {
        this.properties = properties;
        this.client = client;
        this.cipher = cipher;
        this.service = service;
        this.subscriptions = subscriptions;
        this.attempts = attempts;
        this.cards = cards;
        this.members = members;
        this.tenant = tenant;
        this.audit = audit;
        this.team = team;
        this.transaction = transaction;
        this.production = environment.acceptsProfiles(Profiles.of(JHipsterConstants.SPRING_PROFILE_PRODUCTION));
    }

    /** An attempt that is saved and can be sent. {@code cardToken} only for a charge of a saved card. */
    private record Prepared(Long attemptId, Order order, String cardToken) {}

    // --- The owner ---

    /** @return Paymob's page where the owner pays this invoice */
    public String checkout(Long clinicId, Long invoiceId) {
        requireEnabled();
        Prepared prepared = transaction.execute(tx -> {
            ClinicMember owner = tenant.requireOwner(clinicId);
            SubscriptionInvoice invoice = service.requireOpenInvoice(clinicId, invoiceId);
            requireNothingPending(chargesOf(invoice));
            return prepare(PaymobPurpose.CHECKOUT, invoice.getSubscription(), invoice, null, invoice.getTotalAmount(), owner);
        });
        return client.checkoutUrl(open(prepared, client::orderForCheckout));
    }

    /** @return what Paymob's card form needs to save a card. It costs {@link #CARD_CHECK}. */
    public PaymobCardFormDtoEx saveCard(Long clinicId) {
        requireEnabled();
        Prepared prepared = transaction.execute(tx -> {
            ClinicMember owner = tenant.requireOwner(clinicId);
            return prepare(PaymobPurpose.SAVE_CARD, service.lock(clinicId), null, null, CARD_CHECK, owner);
        });
        Intention intention = open(prepared, client::orderForSavingCard);
        return new PaymobCardFormDtoEx(client.checkoutUrl(intention), properties.publicKey(), intention.clientSecret(), CARD_CHECK);
    }

    /** The owner pays an invoice now with their default card. */
    public void payWithCard(Long clinicId, Long invoiceId) {
        requireEnabled();
        Prepared prepared = transaction.execute(tx -> {
            ClinicMember owner = tenant.requireOwner(clinicId);
            SubscriptionInvoice invoice = service.requireOpenInvoice(clinicId, invoiceId);
            SubscriptionCard card = defaultCard(invoice.getSubscription()).orElseThrow(() -> refuse("There is no saved card", "nocard"));
            if (!properties.mayCharge(production, clinicId)) {
                throw refuse("Saved cards of this clinic can't be charged outside production", "chargingoff");
            }
            List<PaymobAttempt> charges = chargesOf(invoice);
            requireNothingPending(charges);
            if (
                last(charges, card)
                    .filter(a -> a.getStartedAt().isAfter(Instant.now().minus(MIN_GAP)))
                    .isPresent()
            ) {
                throw refuse("This card was tried less than an hour ago", "toosoon");
            }
            audit.record(
                invoice.getSubscription().getClinic(),
                owner.getUserProfile(),
                "ClinicSubscription",
                invoice.getSubscription().getId(),
                "PAY_WITH_CARD",
                null,
                "invoice=" + SubscriptionServiceEx.number(invoice) + ";card=" + card.getLastFour()
            );
            return prepareCharge(invoice, card, owner);
        });
        charge(prepared);
    }

    public void useCard(Long clinicId, Long cardId) {
        changeCard(clinicId, cardId, "USE_CARD", (active, card) -> makeDefault(active, card));
    }

    /** Forgets the card and its token. The last one stays while a paid plan renews, or the renewal would fail. */
    public void removeCard(Long clinicId, Long cardId) {
        changeCard(clinicId, cardId, "REMOVE_CARD", (active, card) -> {
            ClinicSubscription subscription = card.getSubscription();
            boolean renews =
                subscription.getStatus() == SubscriptionStatus.ACTIVE && !Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd());
            if (active.size() == 1 && renews) {
                throw refuse("The last card can't be removed while the plan renews", "lastcard");
            }
            boolean wasDefault = Boolean.TRUE.equals(card.getIsDefault());
            card.isDefault(false).removedAt(Instant.now()).tokenCipher("");
            if (wasDefault) {
                active
                    .stream()
                    .filter(c -> !c.equals(card))
                    .findFirst()
                    .ifPresent(c -> c.setIsDefault(true));
            }
        });
    }

    private interface CardChange {
        void apply(List<SubscriptionCard> active, SubscriptionCard card);
    }

    private void changeCard(Long clinicId, Long cardId, String action, CardChange change) {
        transaction.executeWithoutResult(tx -> {
            ClinicMember owner = tenant.requireOwner(clinicId);
            ClinicSubscription subscription = service.lock(clinicId);
            List<SubscriptionCard> active = activeCards(subscription);
            SubscriptionCard card = active
                .stream()
                .filter(c -> c.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
            change.apply(active, card);
            String after = "card=" + card.getLastFour();
            audit.record(subscription.getClinic(), owner.getUserProfile(), "ClinicSubscription", subscription.getId(), action, null, after);
        });
    }

    // --- The job ---

    /**
     * Charges the default card for a renewal whose period has begun. Only during the days of grace: a clinic that is
     * read-only comes back when its owner pays, not by a surprise charge. Upgrades are never charged by themselves.
     */
    public void chargeDue(Long clinicId) {
        if (!properties.mayCharge(production, clinicId)) {
            return;
        }
        Prepared prepared = transaction.execute(tx -> {
            ClinicSubscription subscription = service.lock(clinicId);
            Optional<SubscriptionInvoice> invoice = service.openRenewal(subscription);
            Optional<SubscriptionCard> card = defaultCard(subscription);
            if (subscription.getStatus() != SubscriptionStatus.PAST_DUE || invoice.isEmpty() || card.isEmpty()) {
                return null;
            }
            List<PaymobAttempt> charges = chargesOf(invoice.orElseThrow());
            if (!mayRetry(charges, card.orElseThrow()) || paysNow(subscription)) {
                return null;
            }
            ClinicMember owner = members
                .findFirstByClinic_IdAndRole(clinicId, MemberRole.OWNER)
                .orElseThrow(() -> new IllegalStateException("Clinic " + clinicId + " has no owner"));
            return prepareCharge(invoice.orElseThrow(), card.orElseThrow(), owner);
        });
        if (prepared != null) {
            charge(prepared);
        }
    }

    private static boolean mayRetry(List<PaymobAttempt> charges, SubscriptionCard card) {
        if (charges.stream().anyMatch(a -> a.getStatus() == PENDING)) {
            return false;
        }
        // Counted per card: what an old card did says nothing about a new one.
        long declines = charges
            .stream()
            .filter(a -> a.getStatus() == DECLINED && card.equals(a.getCard()))
            .count();
        if (declines >= MAX_DECLINES) {
            return false;
        }
        return last(charges, card)
            .map(a -> a.getStartedAt().plus(a.getStatus() == NOT_SENT ? MIN_GAP : RETRY_AFTER))
            .filter(next -> next.isAfter(Instant.now()))
            .isEmpty();
    }

    /** The owner may be typing a card on Paymob's page right now. */
    private boolean paysNow(ClinicSubscription subscription) {
        return attempts
            .findFirstBySubscription_IdOrderByIdDesc(subscription.getId())
            .filter(a -> a.getPurpose() == PaymobPurpose.CHECKOUT && a.getStatus() == PENDING)
            .filter(a -> a.getStartedAt().isAfter(Instant.now().minus(MIN_GAP)))
            .isPresent();
    }

    /** Tells the team once about each charge that Paymob hasn't confirmed for an hour. */
    public void reportUnconfirmed() {
        for (Long attemptId : attempts.unreported(Instant.now().minus(MIN_GAP))) {
            Long clinicId = attempts.clinicOf(attemptId).orElseThrow();
            transaction.executeWithoutResult(tx -> {
                service.lock(clinicId);
                attempts
                    .lock(attemptId)
                    .filter(a -> unconfirmed(a) && a.getReportedAt() == null)
                    .ifPresent(a -> {
                        a.setReportedAt(Instant.now());
                        team.unconfirmed(a);
                    });
            });
        }
    }

    // --- The ClinicOS team ---

    /** What the team found in Paymob's dashboard about a charge that Paymob never reported. */
    public void resolveCharge(Long clinicId, Long attemptId, boolean charged, String transactionId, String reason) {
        transaction.executeWithoutResult(tx -> {
            ClinicSubscription subscription = service.lock(clinicId);
            PaymobAttempt attempt = attemptOf(subscription, attemptId);
            if (!unconfirmed(attempt)) {
                throw refuse("Only a charge without an answer for an hour can be settled by hand", "notunconfirmed");
            }
            String id = transactionId == null || transactionId.isBlank() ? null : transactionId.trim();
            if (charged && id == null) {
                throw refuse("A charge needs its Paymob transaction number", "referencerequired");
            }
            String outcome = charged ? "charged;transaction=" + id : "not charged";
            auditTeam(subscription, "RESOLVE_CHARGE", attempt, outcome, reason);
            if (charged) {
                succeed(
                    clinicId,
                    attempt,
                    new Result(Outcome.SUCCEEDED, id, attempt.getAmount(), "EGP", SubscriptionPaymentMethod.CARD, null)
                );
            } else {
                attempt.status(DECLINED).settledAt(Instant.now());
            }
        });
    }

    /** The team gave the money back in a way that Paymob doesn't report, such as a transfer. */
    public void markRefunded(Long clinicId, Long attemptId, String reason) {
        transaction.executeWithoutResult(tx -> {
            ClinicSubscription subscription = service.lock(clinicId);
            PaymobAttempt attempt = attemptOf(subscription, attemptId);
            if (!Boolean.TRUE.equals(attempt.getNeedsRefund())) {
                throw refuse("This payment doesn't wait for a refund", "norefund");
            }
            attempt.status(REFUNDED).needsRefund(false);
            auditTeam(subscription, "REFUND", attempt, "refunded", reason);
        });
    }

    private PaymobAttempt attemptOf(ClinicSubscription subscription, Long attemptId) {
        return attempts
            .lock(attemptId)
            .filter(a -> a.getSubscription().equals(subscription))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    private void auditTeam(ClinicSubscription subscription, String action, PaymobAttempt attempt, String outcome, String reason) {
        // The console shows what follows "reason=" as the reason.
        String after = "payment=" + attempt.getReference() + ";" + outcome + "; reason=" + reason.trim();
        audit.record(subscription.getClinic(), null, "ClinicSubscription", subscription.getId(), action, null, after);
    }

    static boolean unconfirmed(PaymobAttempt attempt) {
        return (
            attempt.getPurpose() == PaymobPurpose.CARD_CHARGE &&
            attempt.getStatus() == PENDING &&
            attempt.getStartedAt().isBefore(Instant.now().minus(MIN_GAP))
        );
    }

    // --- Asking Paymob ---

    private Prepared prepareCharge(SubscriptionInvoice invoice, SubscriptionCard card, ClinicMember owner) {
        return prepare(PaymobPurpose.CARD_CHARGE, invoice.getSubscription(), invoice, card, invoice.getTotalAmount(), owner);
    }

    private Prepared prepare(
        PaymobPurpose purpose,
        ClinicSubscription subscription,
        SubscriptionInvoice invoice,
        SubscriptionCard card,
        BigDecimal amount,
        ClinicMember owner
    ) {
        String cardToken = card != null ? cipher.decrypt(card.getTokenCipher()) : null;
        PaymobAttempt attempt = attempts.saveAndFlush(
            new PaymobAttempt()
                .purpose(purpose)
                .status(PENDING)
                .subscription(subscription)
                .invoice(invoice)
                .card(card)
                .amount(amount)
                .reference("clinicos-" + UUID.randomUUID())
                .needsRefund(false)
                .startedAt(Instant.now())
        );
        String description = invoice != null ? "Clinic OS " + SubscriptionServiceEx.number(invoice) : "ClinicOS card check";
        UserProfile payer = owner.getUserProfile();
        return new Prepared(
            attempt.getId(),
            new Order(amount, description, attempt.getReference(), payer.getFullName(), payer.getPhone()),
            cardToken
        );
    }

    /** Makes the order at Paymob that the owner then pays. */
    private Intention open(Prepared prepared, Function<Order, Intention> create) {
        try {
            Intention intention = create.apply(prepared.order());
            remember(prepared, intention);
            return intention;
        } catch (RuntimeException e) {
            notSent(prepared, e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Paymob is not available", e);
        }
    }

    private void charge(Prepared prepared) {
        String paymentKey;
        try {
            Intention intention = client.orderForCharge(prepared.order());
            remember(prepared, intention);
            paymentKey = intention.paymentKey();
            if (paymentKey == null) {
                throw new IllegalStateException("Paymob returned no payment key. Is paymob.moto-integration-id right?");
            }
        } catch (RuntimeException e) {
            notSent(prepared, e);
            return;
        }
        Result result;
        try {
            result = Result.ofAnswer(client.chargeCard(prepared.cardToken(), paymentKey), prepared.order().amount());
        } catch (RuntimeException e) {
            // Not the message: it can repeat what was sent.
            LOG.error("No readable answer from Paymob for {}: {}. It stays pending", prepared.order().reference(), e.getClass().getName());
            result = new Result(Outcome.PENDING, null, null, null, null, "No readable answer from Paymob");
        }
        settle(prepared.attemptId(), result);
    }

    private void remember(Prepared prepared, Intention intention) {
        transaction.executeWithoutResult(tx ->
            attempts.lock(prepared.attemptId()).ifPresent(a -> a.paymobIntentionId(intention.id()).paymobOrderId(intention.orderId()))
        );
    }

    private void notSent(Prepared prepared, RuntimeException e) {
        LOG.error("Paymob did not accept {}", prepared.order().reference(), e);
        transaction.executeWithoutResult(tx ->
            attempts.lock(prepared.attemptId()).ifPresent(a -> a.status(NOT_SENT).error(shorten(e.getMessage())).settledAt(Instant.now()))
        );
    }

    // --- What Paymob says happened ---

    enum Outcome {
        SUCCEEDED,
        PENDING,
        DECLINED,
        REFUNDED,
        /** Something that changes nothing for us, such as a refund that failed. */
        OTHER,
    }

    /** @param amount what was paid or given back. {@code method} and {@code error} may be null. */
    record Result(
        Outcome outcome,
        String transactionId,
        BigDecimal amount,
        String currency,
        SubscriptionPaymentMethod method,
        String error
    ) {
        /** The answer to a charge of a saved card. Anything unclear counts as pending. */
        static Result ofAnswer(JsonNode answer, BigDecimal asked) {
            boolean pending = answer.path("pending").asBoolean(false);
            JsonNode success = answer.path("success");
            String id = PaymobClientEx.text(answer.path("id"));
            Outcome outcome =
                pending || id == null || !success.isBoolean()
                    ? Outcome.PENDING
                    : success.asBoolean()
                        ? Outcome.SUCCEEDED
                        : Outcome.DECLINED;
            JsonNode cents = answer.path("amount_cents");
            String currency = PaymobClientEx.text(answer.path("currency"));
            return new Result(
                outcome,
                id,
                cents.isNumber() ? BigDecimal.valueOf(cents.asLong(), 2) : asked,
                currency != null ? currency : "EGP",
                SubscriptionPaymentMethod.CARD,
                outcome == Outcome.DECLINED ? declineReason(answer.path("data")) : null
            );
        }

        static String declineReason(JsonNode data) {
            String message = PaymobClientEx.text(data.path("message"));
            String code = PaymobClientEx.text(data.path("txn_response_code"));
            return message != null ? message : code != null ? "Response code " + code : "Declined without a reason";
        }
    }

    /** Settles an attempt. Safe to repeat, and in any order. */
    void settle(Long attemptId, Result result) {
        // Read before the transaction, so that what follows sees everything committed before the lock was granted.
        Long clinicId = attempts.clinicOf(attemptId).orElseThrow();
        transaction.executeWithoutResult(tx -> {
            subscriptions.lockByClinic(clinicId).orElseThrow();
            PaymobAttempt attempt = attempts.lock(attemptId).orElseThrow();
            boolean paid = attempt.getStatus() == SUCCEEDED || attempt.getStatus() == REFUNDED;
            switch (result.outcome()) {
                case SUCCEEDED -> {
                    if (!paid) {
                        succeed(clinicId, attempt, result);
                    } else if (
                        attempt.getPaymobTransactionId() != null && !attempt.getPaymobTransactionId().equals(result.transactionId())
                    ) {
                        paidTwice(attempt, result);
                    }
                }
                case PENDING -> {
                    // A late "pending" must not undo a result.
                    if (attempt.getStatus() == PENDING) {
                        if (result.transactionId() != null) {
                            attempt.setPaymobTransactionId(result.transactionId());
                        }
                        attempt.setError(shorten(result.error()));
                    }
                }
                case DECLINED -> {
                    if (!paid) {
                        // Paymob's answer and its callback both report the same decline.
                        boolean known =
                            attempt.getStatus() == DECLINED && Objects.equals(attempt.getPaymobTransactionId(), result.transactionId());
                        attempt
                            .status(DECLINED)
                            .paymobTransactionId(result.transactionId())
                            .error(shorten(result.error()))
                            .settledAt(Instant.now());
                        if (!known) {
                            team.declined(attempt);
                        }
                    }
                }
                case REFUNDED -> {
                    if (result.amount() != null && result.amount().compareTo(attempt.getAmount()) < 0) {
                        attempt.setError("Partly refunded: " + result.amount().toPlainString());
                    } else {
                        attempt.status(REFUNDED).needsRefund(false);
                    }
                }
                case OTHER -> LOG.info("Paymob reported nothing new for {}", attempt.getReference());
            }
        });
    }

    private void succeed(Long clinicId, PaymobAttempt attempt, Result result) {
        attempt.status(SUCCEEDED).paymobTransactionId(result.transactionId()).error(null).settledAt(Instant.now());
        if (attempt.getPurpose() == PaymobPurpose.SAVE_CARD) {
            return;
        }
        boolean rightAmount = "EGP".equals(result.currency()) && attempt.getAmount().compareTo(result.amount()) == 0;
        if (!rightAmount || !service.payOnline(clinicId, attempt.getInvoice().getId(), result.method(), result.transactionId())) {
            LOG.error("Payment {} has to be refunded", attempt.getReference());
            attempt
                .needsRefund(true)
                .error(rightAmount ? "The invoice was already paid or voided" : "Paid " + result.amount() + " " + result.currency());
            team.refundNeeded(attempt);
        }
    }

    /** One order paid by two transactions: the second gets a record of its own. */
    private void paidTwice(PaymobAttempt first, Result result) {
        if (attempts.existsByPaymobTransactionId(result.transactionId())) {
            return;
        }
        LOG.error("Payment {} was made twice, one has to be refunded", first.getReference());
        PaymobAttempt second = attempts.save(
            new PaymobAttempt()
                .purpose(first.getPurpose())
                .status(SUCCEEDED)
                .subscription(first.getSubscription())
                .invoice(first.getInvoice())
                .amount(result.amount())
                .reference("again-" + result.transactionId())
                .paymobOrderId(first.getPaymobOrderId())
                .paymobTransactionId(result.transactionId())
                .needsRefund(true)
                .error("Paid twice")
                .startedAt(Instant.now())
                .settledAt(Instant.now())
        );
        team.refundNeeded(second);
    }

    // --- Cards ---

    /** The newest card becomes the default: the owner just added it, often because the old one fails. */
    void cardSaved(Long attemptId, String token, String maskedNumber, String brand) {
        Long clinicId = attempts.clinicOf(attemptId).orElseThrow();
        transaction.executeWithoutResult(tx -> {
            ClinicSubscription subscription = subscriptions.lockByClinic(clinicId).orElseThrow();
            PaymobAttempt attempt = attempts.lock(attemptId).orElseThrow();
            if (attempt.getPurpose() != PaymobPurpose.SAVE_CARD || attempt.getCard() != null) {
                // Paymob also sends a token when someone only pays. They didn't ask us to keep that card.
                return;
            }
            List<SubscriptionCard> active = activeCards(subscription);
            SubscriptionCard card = active
                .stream()
                .filter(c -> cipher.decrypt(c.getTokenCipher()).equals(token))
                .findFirst()
                .orElseGet(() ->
                    cards.save(
                        new SubscriptionCard()
                            .subscription(subscription)
                            .tokenCipher(cipher.encrypt(token))
                            .lastFour(lastFour(maskedNumber))
                            .brand(brand)
                            .isDefault(false)
                            .addedAt(Instant.now())
                    )
                );
            makeDefault(active, card);
            attempt.setCard(card);
            team.cardSaved(card);
        });
    }

    private static void makeDefault(List<SubscriptionCard> active, SubscriptionCard card) {
        active.forEach(c -> c.setIsDefault(false));
        card.setIsDefault(true);
    }

    private static String lastFour(String maskedNumber) {
        String number = maskedNumber == null ? "" : maskedNumber.trim();
        return number.length() < 4 ? "????" : number.substring(number.length() - 4);
    }

    private List<SubscriptionCard> activeCards(ClinicSubscription subscription) {
        return cards.findBySubscription_IdAndRemovedAtIsNullOrderByIsDefaultDescIdDesc(subscription.getId());
    }

    private Optional<SubscriptionCard> defaultCard(ClinicSubscription subscription) {
        return activeCards(subscription).stream().findFirst();
    }

    // --- Shared ---

    private List<PaymobAttempt> chargesOf(SubscriptionInvoice invoice) {
        return attempts.findByInvoice_IdAndPurposeOrderByIdDesc(invoice.getId(), PaymobPurpose.CARD_CHARGE);
    }

    private static Optional<PaymobAttempt> last(List<PaymobAttempt> charges, SubscriptionCard card) {
        return charges
            .stream()
            .filter(a -> card.equals(a.getCard()))
            .findFirst();
    }

    private static void requireNothingPending(List<PaymobAttempt> charges) {
        if (charges.stream().anyMatch(a -> a.getStatus() == PENDING)) {
            throw refuse("A payment with the saved card is not confirmed yet", "paymentpending");
        }
    }

    private void requireEnabled() {
        if (!properties.enabled()) {
            throw refuse("Online payment is not set up", "paymoboff");
        }
    }

    static String shorten(String text) {
        return text == null || text.length() <= 255 ? text : text.substring(0, 255);
    }

    private static BadRequestAlertException refuse(String message, String key) {
        return new BadRequestAlertException(message, ENTITY_NAME, key);
    }
}

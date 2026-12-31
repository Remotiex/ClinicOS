package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.DECLINED;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.NOT_SENT;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.PENDING;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.REFUNDED;
import static com.remotiex.clinicos.domain.enumeration.PaymobStatus.SUCCEEDED;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.ACTIVE;
import static com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.PAST_DUE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.remotiex.clinicos.domain.PaymobAttempt;
import com.remotiex.clinicos.domain.PaymobCallback;
import com.remotiex.clinicos.domain.SubscriptionCard;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceStatus;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import com.remotiex.clinicos.repository.ex.PaymobAttemptRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymobCallbackRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionCardRepositoryEx;
import com.remotiex.clinicos.service.ex.PaymobClientEx.Intention;
import com.remotiex.clinicos.service.ex.PaymobClientEx.Order;
import com.remotiex.clinicos.service.ex.dto.AdminAttentionEx;
import com.remotiex.clinicos.service.ex.dto.PaymobCardFormDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionDtoEx;
import com.remotiex.clinicos.service.ex.dto.SubscriptionInvoiceDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.AddClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.SubscriptionPaymentVM;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Paying ClinicOS through Paymob, which is replaced here. Its callbacks are signed as the real ones are. */
@AutoConfigureMockMvc
@TestPropertySource(
    properties = {
        "paymob.secret-key=test-key",
        "paymob.public-key=public",
        "paymob.hmac-secret=" + PaymobExIT.HMAC,
        "paymob.card-key=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "paymob.card-integration-id=11",
        "paymob.moto-integration-id=22",
        "paymob.callback-url=https://api.test/callback",
        "paymob.return-url=https://app.test/subscription",
        "paymob.billing-email=billing@app.test",
    }
)
class PaymobExIT extends AbstractVisitExIT {

    static final String HMAC = "hmac-for-tests";

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final LocalDate TRIAL_END = LocalDate.of(2027, 1, 31);
    private static final int TOTAL = 56886;

    @MockitoSpyBean
    private ClinicClockEx clock;

    @MockitoBean
    private PaymobClientEx paymob;

    @MockitoBean
    private SlackSenderEx slack;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PaymobServiceEx service;

    @Autowired
    private OwnerSubscriptionServiceEx owner;

    @Autowired
    private AdminSubscriptionServiceEx team;

    @Autowired
    private AdminMonitoringServiceEx monitoring;

    @Autowired
    private ClinicOnboardingServiceEx onboarding;

    @Autowired
    private SubscriptionJobEx job;

    @Autowired
    private PaymobAttemptRepositoryEx attempts;

    @Autowired
    private PaymobCallbackRepositoryEx callbacks;

    @Autowired
    private SubscriptionCardRepositoryEx cards;

    private final AtomicLong ids = new AtomicLong(1000);
    private Long id;

    @BeforeEach
    void unpaidClinic() {
        doReturn(TRIAL_END.minusDays(14)).when(clock).today();
        AddClinicVM vm = new AddClinicVM();
        vm.setName("Pays online");
        id = onboarding.addClinicForCurrentUser(vm).clinicId();
        owner.choosePlan(id, packageOnSale("SOLO").getId());
        when(paymob.orderForCheckout(any())).thenAnswer(i -> intention());
        when(paymob.orderForSavingCard(any())).thenAnswer(i -> intention());
        when(paymob.orderForCharge(any())).thenAnswer(i -> intention());
        when(paymob.checkoutUrl(any())).thenReturn("https://paymob.test/page");
        doReturn(TRIAL_END).when(clock).today();
        runJob();
        assertThat(now().status()).isEqualTo(PAST_DUE);
    }

    // --- Checkout ---

    @Test
    void onlyTheCallbackMarksAnInvoicePaid() throws Exception {
        assertThat(service.checkout(id, invoice().id())).isEqualTo("https://paymob.test/page");
        assertThat(now().status()).isEqualTo(PAST_DUE);
        assertThat(now().lastAttempt().status()).isEqualTo(PENDING);

        send(paid(last(), TOTAL), true);
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().lastAttempt().status()).isEqualTo(SUCCEEDED);
        assertThat(now().invoices().getFirst())
            .extracting(SubscriptionInvoiceDtoEx::paymentMethod, SubscriptionInvoiceDtoEx::paymentReference)
            .containsExactly(SubscriptionPaymentMethod.CARD, last().getPaymobTransactionId());
    }

    @Test
    void aWalletIsRecordedAsAWallet() throws Exception {
        service.checkout(id, invoice().id());
        ObjectNode callback = paid(last(), TOTAL);
        ((ObjectNode) callback.path("source_data")).put("type", "wallet");
        send(callback, true);
        assertThat(now().invoices().getFirst().paymentMethod()).isEqualTo(SubscriptionPaymentMethod.WALLET);
    }

    @Test
    void anUnsignedOrChangedCallbackIsRefusedAndNotStored() throws Exception {
        service.checkout(id, invoice().id());
        ObjectNode callback = paid(last(), TOTAL);
        String signature = PaymobSignatureEx.sign(HMAC, PaymobSignatureEx.signedText(false, callback));
        callback.put("amount_cents", 1);
        String body = JSON.writeValueAsString(JSON.createObjectNode().put("type", "TRANSACTION").set("obj", callback));
        String url = "/api/ex/public/paymob/callback";
        request(post(url).param("hmac", signature).contentType(MediaType.APPLICATION_JSON).content(body).with(anonymous())).andExpect(
            status().isUnauthorized()
        );
        request(post(url).contentType(MediaType.APPLICATION_JSON).content(body).with(anonymous())).andExpect(status().isUnauthorized());
        request(post(url).contentType(MediaType.APPLICATION_JSON).content("no").with(anonymous())).andExpect(status().isBadRequest());
        assertThat(callbacks.count()).isZero();
        assertThat(now().status()).isEqualTo(PAST_DUE);
    }

    @Test
    void theSameCallbackTwicePaysOnceAndALateFailureChangesNothing() throws Exception {
        service.checkout(id, invoice().id());
        ObjectNode callback = paid(last(), TOTAL);
        send(callback, true);
        send(callback, true);
        assertThat(callbacks.count()).isEqualTo(1);
        send(transaction(last(), TOTAL, false), true);
        assertThat(now().lastAttempt().status()).isEqualTo(SUCCEEDED);
        assertThat(team.get(id).onlinePayments())
            .hasSize(1)
            .noneMatch(p -> p.needsRefund());
    }

    @Test
    void aDeclinedCardCanBeReplacedOnTheSamePage() throws Exception {
        service.checkout(id, invoice().id());
        ObjectNode pending = transaction(last(), TOTAL, false).put("pending", true);
        send(pending, true);
        assertThat(now().lastAttempt().status()).isEqualTo(PENDING);
        send(transaction(last(), TOTAL, false), true);
        assertThat(now().lastAttempt().status()).isEqualTo(DECLINED);
        assertThat(team.get(id).onlinePayments().getFirst().error()).isEqualTo("Insufficient funds");
        send(paid(last(), TOTAL), true);
        assertThat(now().status()).isEqualTo(ACTIVE);
    }

    @Test
    void moneyThatPaysForNothingHasToBeRefunded() throws Exception {
        service.checkout(id, invoice().id());
        PaymobAttempt first = last();
        service.checkout(id, invoice().id());
        PaymobAttempt second = last();
        send(paid(first, TOTAL), true);
        send(paid(second, TOTAL), true);
        assertThat(attention()).containsExactly(AdminAttentionEx.Kind.REFUND_NEEDED);
        assertThat(attempts.findById(second.getId()).orElseThrow().getNeedsRefund()).isTrue();

        // A second transaction on the order that already paid.
        send(paid(first, TOTAL), true);
        assertThat(team.get(id).onlinePayments())
            .filteredOn(p -> p.needsRefund())
            .hasSize(2);

        // Paymob reports the refund as a transaction of its own.
        ObjectNode refund = paid(second, TOTAL).put("is_refund", true).put("has_parent_transaction", true);
        refund.put("parent_transaction", Long.parseLong(second.getPaymobTransactionId()));
        send(refund, true);
        assertThat(attempts.findById(second.getId()).orElseThrow().getStatus()).isEqualTo(REFUNDED);

        Long left = team
            .get(id)
            .onlinePayments()
            .stream()
            .filter(p -> p.needsRefund())
            .findFirst()
            .orElseThrow()
            .id();
        service.markRefunded(id, left, "sent by InstaPay");
        assertRefused("norefund", () -> service.markRefunded(id, left, "again"));
        assertThat(attention()).isEmpty();
        assertThat(now().status()).isEqualTo(ACTIVE);
    }

    @Test
    void aWrongAmountPaysNothing() throws Exception {
        service.checkout(id, invoice().id());
        send(paid(last(), 100), true);
        assertThat(now().status()).isEqualTo(PAST_DUE);
        assertThat(team.get(id).onlinePayments().getFirst().needsRefund()).isTrue();
    }

    @Test
    void aCallbackThatIsNotOursIsKeptButChangesNothing() throws Exception {
        service.checkout(id, invoice().id());
        ObjectNode callback = paid(last(), TOTAL);
        ((ObjectNode) callback.path("order")).put("id", 1).put("merchant_order_id", "someone-else");
        send(callback, true);
        assertThat(callbacks.findAll()).singleElement().extracting(PaymobCallback::getError).isEqualTo("No such payment");
        assertThat(now().status()).isEqualTo(PAST_DUE);
    }

    @Test
    void theJobRepeatsACallbackThatFailedHere() {
        service.checkout(id, invoice().id());
        ObjectNode callback = paid(last(), TOTAL);
        String body = JSON.writeValueAsString(JSON.createObjectNode().put("type", "TRANSACTION").set("obj", callback));
        callbacks.saveAndFlush(new PaymobCallback().eventKey("failed").payload(body).receivedAt(Instant.now()));
        runJob();
        assertThat(now().status()).isEqualTo(ACTIVE);
    }

    @Test
    void paymobBeingDownIsSaidAtOnce() {
        doThrow(new IllegalStateException("down")).when(paymob).orderForCheckout(any());
        assertThatThrownBy(() -> service.checkout(id, invoice().id())).isInstanceOfSatisfying(ResponseStatusException.class, e ->
            assertThat(e.getStatusCode().value()).isEqualTo(502)
        );
        assertThat(now().lastAttempt().status()).isEqualTo(NOT_SENT);
    }

    // --- Saved cards ---

    @Test
    void savingACardCostsFivePoundsAndPaysNoInvoice() throws Exception {
        PaymobCardFormDtoEx form = service.saveCard(id);
        assertThat(form.url()).isEqualTo("https://paymob.test/page");
        assertThat(form.publicKey()).isEqualTo("public");
        assertThat(form.clientSecret()).isNotBlank();
        assertThat(form.amount()).isEqualByComparingTo(last().getAmount());
        assertThat(form.toString()).doesNotContain(form.clientSecret());
        assertThat(last().getAmount()).isEqualByComparingTo("5");
        assertThat(last().getInvoice()).isNull();
        send(paid(last(), 500), true);
        assertThat(now().lastAttempt().cardSaved()).isFalse();
        sendCard(last(), "tok-1", "1111");
        assertThat(now().lastAttempt().cardSaved()).isTrue();
        assertThat(now().cards())
            .singleElement()
            .matches(c -> c.lastFour().equals("1111") && c.isDefault());
        assertThat(now().status()).isEqualTo(PAST_DUE);
        assertThat(cards.findAll()).noneMatch(c -> c.getTokenCipher().contains("tok-1"));
        assertThat(callbacks.findAll()).noneMatch(c -> c.getPayload().contains("tok-1"));
    }

    @Test
    void noCardFormWhilePaymobIsDown() {
        doThrow(new IllegalStateException("down")).when(paymob).orderForSavingCard(any());
        assertThatThrownBy(() -> service.saveCard(id)).isInstanceOfSatisfying(ResponseStatusException.class, e ->
            assertThat(e.getStatusCode().value()).isEqualTo(502)
        );
        assertThat(now().lastAttempt().status()).isEqualTo(NOT_SENT);
    }

    @Test
    void aCardUsedOnlyToPayIsNotKept() throws Exception {
        service.checkout(id, invoice().id());
        sendCard(last(), "tok-1", "1111");
        assertThat(now().cards()).isEmpty();
    }

    @Test
    void theSameCardIsKeptOnceAndTheNewestIsTheDefault() throws Exception {
        saveCard("tok-1", "1111");
        saveCard("tok-2", "2222");
        assertThat(now().cards())
            .extracting(c -> c.lastFour())
            .containsExactly("2222", "1111");
        saveCard("tok-1", "1111");
        assertThat(now().cards())
            .extracting(c -> c.lastFour())
            .containsExactly("1111", "2222");
        service.useCard(id, now().cards().getLast().id());
        em.flush();
        assertThat(now().cards().getFirst()).matches(c -> c.lastFour().equals("2222") && c.isDefault());
    }

    @Test
    void theLastCardStaysWhileThePlanRenews() throws Exception {
        saveCard("tok-1", "1111");
        saveCard("tok-2", "2222");
        charge(true, false);
        service.payWithCard(id, invoice().id());
        assertThat(now().status()).isEqualTo(ACTIVE);

        service.removeCard(id, now().cards().getFirst().id());
        em.flush();
        assertThat(now().cards())
            .singleElement()
            .matches(c -> c.lastFour().equals("1111") && c.isDefault());
        assertThat(cards.findAll())
            .filteredOn(c -> c.getRemovedAt() != null)
            .allMatch(c -> c.getTokenCipher().isEmpty());
        assertRefused("lastcard", () -> service.removeCard(id, now().cards().getFirst().id()));
        assertThatThrownBy(() -> service.removeCard(id, -1L)).isInstanceOf(ResponseStatusException.class);
    }

    // --- Charging a saved card ---

    @Test
    void aRenewalIsChargedByItselfAndTheCallbackChangesNothingMore() throws Exception {
        saveCard("tok-1", "1111");
        charge(true, false);
        runJob();
        verify(paymob).chargeCard("tok-1", "payment-key");
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(last().getPurpose()).isEqualTo(PaymobPurpose.CARD_CHARGE);

        ObjectNode callback = paid(last(), TOTAL).put("id", Long.parseLong(last().getPaymobTransactionId()));
        send(callback, true);
        assertThat(team.get(id).onlinePayments()).noneMatch(p -> p.needsRefund());
        runJob();
        verify(paymob, times(1)).chargeCard(anyString(), anyString());
    }

    @Test
    void aDeclinedCardIsTriedFourTimesADayApart() throws Exception {
        saveCard("tok-1", "1111");
        charge(false, false);
        for (int tries = 1; tries <= 4; tries++) {
            runJob();
            runJob();
            verify(paymob, times(tries)).chargeCard(anyString(), anyString());
            pass(Duration.ofHours(25));
        }
        runJob();
        verify(paymob, times(4)).chargeCard(anyString(), anyString());
        assertThat(now().status()).isEqualTo(PAST_DUE);

        // A new card starts a new count.
        saveCard("tok-2", "2222");
        runJob();
        verify(paymob).chargeCard("tok-2", "payment-key");
    }

    @Test
    void aChargeWithoutAnAnswerIsNeverRepeated() throws Exception {
        saveCard("tok-1", "1111");
        doThrow(new IllegalStateException("timeout")).when(paymob).chargeCard(anyString(), anyString());
        runJob();
        assertThat(now().lastAttempt().status()).isEqualTo(PENDING);
        assertRefused("paymentpending", () -> service.payWithCard(id, invoice().id()));
        assertRefused("paymentpending", () -> service.checkout(id, invoice().id()));
        Long charge = last().getId();
        assertRefused("notunconfirmed", () -> service.resolveCharge(id, charge, false, null, "too early"));
        assertThat(attention()).doesNotContain(AdminAttentionEx.Kind.CHARGE_UNCONFIRMED);

        pass(Duration.ofHours(30));
        runJob();
        verify(paymob, times(1)).chargeCard(anyString(), anyString());
        assertThat(attention()).contains(AdminAttentionEx.Kind.CHARGE_UNCONFIRMED);
        assertRefused("referencerequired", () -> service.resolveCharge(id, charge, true, " ", "seen in Paymob"));
        service.resolveCharge(id, charge, true, "777", "seen in Paymob");
        assertThat(now().status()).isEqualTo(ACTIVE);
        assertThat(now().invoices().getFirst().paymentReference()).isEqualTo("777");
    }

    @Test
    void aChargeThatNeverHappenedCanBeTriedAgain() throws Exception {
        saveCard("tok-1", "1111");
        doThrow(new IllegalStateException("timeout")).when(paymob).chargeCard(anyString(), anyString());
        runJob();
        pass(Duration.ofHours(2));
        service.resolveCharge(id, last().getId(), false, null, "not in Paymob");
        assertThat(service.checkout(id, invoice().id())).isNotNull();
    }

    @Test
    void anUnclearAnswerCountsAsPending() throws Exception {
        saveCard("tok-1", "1111");
        doReturn(JSON.readTree("{\"detail\":\"what?\"}")).when(paymob).chargeCard(anyString(), anyString());
        runJob();
        assertThat(now().lastAttempt().status()).isEqualTo(PENDING);
    }

    @Test
    void aChargeThatWasNotSentIsTriedAgainAfterAnHour() throws Exception {
        saveCard("tok-1", "1111");
        doThrow(new IllegalStateException("down")).when(paymob).orderForCharge(any());
        runJob();
        assertThat(now().lastAttempt().status()).isEqualTo(NOT_SENT);
        runJob();
        verify(paymob, times(1)).orderForCharge(any());
        pass(Duration.ofMinutes(61));
        runJob();
        verify(paymob, times(2)).orderForCharge(any());
        verify(paymob, never()).chargeCard(anyString(), anyString());
    }

    @Test
    void nothingIsChargedWhileTheOwnerIsOnPaymobsPage() throws Exception {
        saveCard("tok-1", "1111");
        charge(true, false);
        service.checkout(id, invoice().id());
        runJob();
        verify(paymob, never()).chargeCard(anyString(), anyString());
        pass(Duration.ofMinutes(61));
        runJob();
        verify(paymob).chargeCard(anyString(), anyString());
    }

    @Test
    void theOwnerCanTryAgainAfterAnHour() throws Exception {
        assertRefused("nocard", () -> service.payWithCard(id, invoice().id()));
        saveCard("tok-1", "1111");
        charge(false, false);
        service.payWithCard(id, invoice().id());
        assertRefused("toosoon", () -> service.payWithCard(id, invoice().id()));
        pass(Duration.ofMinutes(61));
        charge(true, false);
        service.payWithCard(id, invoice().id());
        assertThat(now().status()).isEqualTo(ACTIVE);
    }

    // --- Who may ---

    @Test
    void someoneElsesClinicAndHandTypedCardPaymentsAreRefused() throws Exception {
        assertRefused("invalidmethod", () ->
            team.recordPayment(id, invoice().id(), new SubscriptionPaymentVM(SubscriptionPaymentMethod.CARD, new BigDecimal("568.86"), "1"))
        );
        service.checkout(id, invoice().id());
        Long attempt = last().getId();
        assertThatThrownBy(() -> service.markRefunded(clinicId, attempt, "x")).isInstanceOf(ResponseStatusException.class);
        String base = "/api/admin/ex/clinics/" + id + "/subscription/online-payments/" + attempt + "/refunded";
        request(
            post(base).contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"x\"}").with(user("m").roles("MANAGEMENT"))
        ).andExpect(status().isForbidden());
        request(post("/api/ex/clinics/" + id + "/subscription/cards").with(user("visit-it-nobody").roles("USER"))).andExpect(
            status().is4xxClientError()
        );
    }

    // --- The team's Slack channel ---

    @Test
    void theTeamHearsAboutCardsPaymentsAndDeclines() throws Exception {
        assertThat(told()).satisfiesExactly(
            text -> assertThat(text).contains("New clinic", "Clinic: Pays online (no. " + id + ")"),
            text -> assertThat(text).contains("Payment due, no saved card", "Solo, monthly", "568.86 EGP")
        );
        saveCard("token-1", "4242");
        assertThat(told()).singleElement().asString().contains("Card saved", "Visa ending 4242").doesNotContain("token-1");

        charge(false, false);
        runJob();
        assertThat(told()).singleElement().asString().contains("Payment declined", "Saved card", "Insufficient funds");
        // Paymob then reports the same decline.
        ObjectNode same = transaction(last(), TOTAL, false);
        same.put("id", Long.parseLong(last().getPaymobTransactionId()));
        send(same, true);
        assertThat(told()).isEmpty();

        pass(Duration.ofHours(25));
        charge(true, false);
        runJob();
        assertThat(told()).singleElement().asString().contains("First payment", "568.86 EGP with VAT", "Card", "Paid until: 2027-02-27");
    }

    @Test
    void theTeamHearsOnceAboutAnUnconfirmedChargeAndAboutMoneyToRefund() throws Exception {
        saveCard("token-1", "4242");
        when(paymob.chargeCard(anyString(), anyString())).thenThrow(new IllegalStateException("timeout"));
        told();
        runJob();
        assertThat(told()).as("within the hour").isEmpty();
        pass(Duration.ofMinutes(61));
        runJob();
        assertThat(told()).singleElement().asString().contains("never confirmed", last().getReference());
        runJob();
        assertThat(told()).isEmpty();

        send(paid(last(), 100), true);
        assertThat(told()).singleElement().asString().contains("Payment to refund", "Paid 1.00 EGP");
    }

    // --- Helpers ---

    /** What was sent since the last time this was asked. */
    private List<String> told() {
        em.flush();
        ArgumentCaptor<String> texts = ArgumentCaptor.forClass(String.class);
        verify(slack, atLeast(0)).send(texts.capture());
        clearInvocations(slack);
        return texts.getAllValues();
    }

    /** A request leaves nobody signed in; the owner of the test stays. */
    private ResultActions request(RequestBuilder request) throws Exception {
        SecurityContext signedIn = SecurityContextHolder.getContext();
        try {
            return mvc.perform(request);
        } finally {
            SecurityContextHolder.setContext(signedIn);
        }
    }

    private Intention intention() {
        long number = ids.incrementAndGet();
        return new Intention("pi-" + number, String.valueOf(number), "secret", "payment-key");
    }

    private SubscriptionDtoEx now() {
        return owner.get(id);
    }

    private SubscriptionInvoiceDtoEx invoice() {
        return now()
            .invoices()
            .stream()
            .filter(i -> i.status() == SubscriptionInvoiceStatus.OPEN)
            .findFirst()
            .orElseThrow();
    }

    private PaymobAttempt last() {
        return attempts.findById(now().lastAttempt().id()).orElseThrow();
    }

    private void runJob() {
        em.flush();
        job.run();
        em.flush();
    }

    private void saveCard(String token, String lastFour) throws Exception {
        service.saveCard(id);
        sendCard(last(), token, lastFour);
        em.flush();
    }

    /** What the next charges of a saved card answer. */
    private void charge(boolean success, boolean pending) {
        when(paymob.chargeCard(anyString(), anyString())).thenAnswer(i -> {
            ObjectNode answer = JSON.createObjectNode().put("id", ids.incrementAndGet()).put("success", success).put("pending", pending);
            answer.put("amount_cents", TOTAL).put("currency", "EGP");
            answer.putObject("data").put("message", "Insufficient funds");
            return answer;
        });
    }

    /** Makes everything so far happen earlier. */
    private void pass(Duration time) {
        attempts.findAll().forEach(a -> a.setStartedAt(a.getStartedAt().minus(time)));
        em.flush();
    }

    private List<AdminAttentionEx.Kind> attention() {
        em.flush();
        return monitoring
            .attention()
            .stream()
            .filter(a -> a.clinicId().equals(id))
            .map(AdminAttentionEx::kind)
            .filter(k -> k == AdminAttentionEx.Kind.REFUND_NEEDED || k == AdminAttentionEx.Kind.CHARGE_UNCONFIRMED)
            .toList();
    }

    private ObjectNode paid(PaymobAttempt attempt, int cents) {
        return transaction(attempt, cents, true);
    }

    private ObjectNode transaction(PaymobAttempt attempt, int cents, boolean success) {
        ObjectNode obj = JSON.createObjectNode();
        obj.put("id", ids.incrementAndGet()).put("amount_cents", cents).put("currency", "EGP");
        obj.put("success", success).put("pending", false).put("error_occured", false);
        obj.putObject("order").put("id", Long.parseLong(attempt.getPaymobOrderId())).put("merchant_order_id", attempt.getReference());
        obj.putObject("source_data").put("type", "card").put("pan", "1111").put("sub_type", "Visa");
        obj.putObject("data").put("message", success ? "Approved" : "Insufficient funds");
        return obj;
    }

    private void sendCard(PaymobAttempt attempt, String token, String lastFour) throws Exception {
        ObjectNode obj = JSON.createObjectNode();
        obj.put("id", ids.incrementAndGet())
            .put("token", token)
            .put("masked_pan", "xxxx-xxxx-xxxx-" + lastFour);
        obj.put("card_subtype", "Visa").put("order_id", attempt.getPaymobOrderId());
        obj.put("next_payment_intention", attempt.getPaymobIntentionId());
        send(obj, false);
    }

    private void send(ObjectNode obj, boolean transaction) throws Exception {
        String body = JSON.writeValueAsString(
            JSON.createObjectNode()
                .put("type", transaction ? "TRANSACTION" : "TOKEN")
                .set("obj", obj)
        );
        String signature = PaymobSignatureEx.sign(HMAC, PaymobSignatureEx.signedText(!transaction, obj));
        request(
            post("/api/ex/public/paymob/callback")
                .param("hmac", signature)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .with(anonymous())
        ).andExpect(status().isOk());
        em.flush();
    }

    private static void assertRefused(String key, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BadRequestAlertException.class, e -> assertThat(e.getErrorKey()).isEqualTo(key));
    }
}

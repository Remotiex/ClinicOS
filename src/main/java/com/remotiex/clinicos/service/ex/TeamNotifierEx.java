package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.PaymobAttempt;
import com.remotiex.clinicos.domain.SubscriptionCard;
import com.remotiex.clinicos.domain.SubscriptionInvoice;
import com.remotiex.clinicos.domain.SubscriptionPayment;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.BillingInterval;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.SubscriptionInvoiceKind;
import com.remotiex.clinicos.domain.enumeration.SubscriptionPaymentMethod;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * What the ClinicOS team reads in Slack: sign-ups, and what clinics pay us. It names the clinic, never its owner's phone
 * number, its staff or anything about its patients.
 */
@Component
public class TeamNotifierEx {

    private final SlackSenderEx slack;

    public TeamNotifierEx(SlackSenderEx slack) {
        this.slack = slack;
    }

    public void clinicSignedUp(ClinicSubscription subscription) {
        boolean trial = subscription.getStatus() == SubscriptionStatus.TRIALING;
        message(trial ? ":hospital: *New clinic*" : ":hospital: *New clinic of an existing owner*", subscription)
            .line("Package", trial ? null : plan(subscription.getPlanVersion()))
            .line("Clicked", subscription.getWantedPlan() == null ? null : subscription.getWantedPlan().getCode())
            .line("Trial until", trial ? subscription.getCoveredUntil().minusDays(1) : null)
            .send();
    }

    /** @param first the clinic never paid before */
    public void paid(SubscriptionInvoice invoice, SubscriptionPayment payment, boolean first) {
        String title = first
            ? ":rocket: *First payment*"
            : invoice.getKind() == SubscriptionInvoiceKind.UPGRADE
                ? ":arrow_up: *Upgrade paid*"
                : ":moneybag: *Subscription renewed*";
        message(title, invoice.getSubscription())
            .line("Plan", plan(invoice.getPlanVersion()))
            .line("Amount", amount(payment.getAmount()) + " with VAT")
            .line("Paid by", method(payment.getMethod()))
            .line("Invoice", SubscriptionServiceEx.number(invoice))
            .line("Paid until", invoice.getPeriodEnd().minusDays(1))
            .send();
    }

    /** The trial or the paid period is over, and no saved card can pay for the next one. */
    public void unpaidWithoutCard(ClinicSubscription subscription, SubscriptionInvoice invoice) {
        message(":identification_card: *Payment due, no saved card*", subscription)
            .line("Plan", plan(invoice.getPlanVersion()))
            .line("Amount", amount(invoice.getTotalAmount()) + " with VAT")
            .line("Invoice", SubscriptionServiceEx.number(invoice))
            .line("Read-only from", subscription.getCoveredUntil().plusDays(subscription.getGraceDays()))
            .send();
    }

    /** @param fits the package we suggest to the owner, or null when none has room */
    public void endedWithoutPackage(ClinicSubscription subscription, SubscriptionPlanVersion fits) {
        message(":grey_question: *Time is up, no package chosen*", subscription)
            .line("Fits", plan(fits))
            .line("Read-only from", subscription.getCoveredUntil().plusDays(subscription.getGraceDays()))
            .send();
    }

    public void readOnly(ClinicSubscription subscription) {
        boolean cancelled = Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd());
        message(":lock: *Clinic is now read-only*", subscription)
            .line(
                "Reason",
                cancelled
                    ? "The subscription was cancelled"
                    : subscription.getPlanVersion() == null
                        ? "No package was chosen"
                        : "The invoice wasn't paid"
            )
            .send();
    }

    public void cancelled(ClinicSubscription subscription, String reason) {
        message(":octagonal_sign: *Subscription cancelled*", subscription)
            .line("Plan", plan(subscription.getPlanVersion()))
            .line("Works until", subscription.getCoveredUntil().minusDays(1))
            .line("By", actor())
            .line("Reason", reason)
            .send();
    }

    public void invoiceVoided(SubscriptionInvoice invoice, String reason) {
        message(":receipt: *Invoice voided*", invoice.getSubscription())
            .line("Invoice", SubscriptionServiceEx.number(invoice))
            .line("Amount", amount(invoice.getTotalAmount()) + " with VAT")
            .line("By", actor())
            .line("Reason", reason)
            .send();
    }

    public void cardSaved(SubscriptionCard card) {
        message(":credit_card: *Card saved*", card.getSubscription())
            .line("Card", (card.getBrand() == null ? "" : card.getBrand() + " ") + "ending " + card.getLastFour())
            .send();
    }

    public void declined(PaymobAttempt attempt) {
        boolean cardCheck = attempt.getPurpose() == PaymobPurpose.SAVE_CARD;
        attempt(cardCheck ? ":warning: *New card declined*" : ":warning: *Payment declined*", attempt)
            .line("Reason", attempt.getError())
            .send();
    }

    public void refundNeeded(PaymobAttempt attempt) {
        attempt(":rotating_light: *Payment to refund in Paymob*", attempt)
            .line("Reason", attempt.getError())
            .line("Paymob transaction", attempt.getPaymobTransactionId())
            .send();
    }

    public void unconfirmed(PaymobAttempt attempt) {
        attempt(":question: *Paymob never confirmed a charge*", attempt)
            .line("Reference", attempt.getReference())
            .line("To do", "Look it up in Paymob, then settle it on the clinic's page in the console")
            .send();
    }

    private Message attempt(String title, PaymobAttempt attempt) {
        SubscriptionInvoice invoice = attempt.getInvoice();
        return message(title, attempt.getSubscription())
            .line("Amount", amount(attempt.getAmount()))
            .line("Invoice", invoice == null ? null : SubscriptionServiceEx.number(invoice))
            .line("How", attempt.getPurpose() == PaymobPurpose.CARD_CHARGE ? "Saved card" : "Paymob's page");
    }

    private Message message(String title, ClinicSubscription subscription) {
        Clinic clinic = subscription.getClinic();
        return new Message(title).line("Clinic", clinic.getName() + " (no. " + clinic.getId() + ")");
    }

    private static String plan(SubscriptionPlanVersion plan) {
        if (plan == null) {
            return null;
        }
        String interval = plan.getBillingInterval() == BillingInterval.YEARLY ? "yearly" : "monthly";
        return plan.getNameEn() + ", " + interval;
    }

    private static String amount(BigDecimal amount) {
        return String.format(java.util.Locale.ENGLISH, "%,.2f EGP", amount);
    }

    private static String method(SubscriptionPaymentMethod method) {
        return switch (method) {
            case INSTAPAY -> "InstaPay";
            case CASH -> "Cash";
            case BANK_TRANSFER -> "Bank transfer";
            case CARD -> "Card";
            case WALLET -> "Mobile wallet";
        };
    }

    private static String actor() {
        return SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM);
    }

    private final class Message {

        private final StringBuilder text;

        private Message(String title) {
            this.text = new StringBuilder(title);
        }

        private Message line(String label, Object value) {
            String shown =
                value == null ? "" : SlackSenderEx.escape(value instanceof LocalDate day ? day.toString() : String.valueOf(value));
            if (!shown.isEmpty()) {
                text.append("\n• ").append(label).append(": ").append(shown);
            }
            return this;
        }

        private void send() {
            slack.send(text.toString());
        }
    }
}

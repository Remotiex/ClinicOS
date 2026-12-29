package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Issues renewal invoices, ends trials, cover and grace, and charges saved cards. Hourly rather than at midnight:
 * Egypt's clocks skip the hour after midnight once a year, and a missed run is caught up an hour later. Two servers
 * may run it at once, because each subscription is locked while it changes and only changes when a date has passed.
 */
@Component
public class SubscriptionJobEx {

    private static final Logger LOG = LoggerFactory.getLogger(SubscriptionJobEx.class);

    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final SubscriptionServiceEx service;
    private final PaymobServiceEx paymob;
    private final PaymobCallbackServiceEx callbacks;
    private final ClinicClockEx clock;

    public SubscriptionJobEx(
        ClinicSubscriptionRepositoryEx subscriptions,
        SubscriptionServiceEx service,
        PaymobServiceEx paymob,
        PaymobCallbackServiceEx callbacks,
        ClinicClockEx clock
    ) {
        this.subscriptions = subscriptions;
        this.service = service;
        this.paymob = paymob;
        this.callbacks = callbacks;
        this.clock = clock;
    }

    @Scheduled(cron = "0 5 * * * *")
    public void run() {
        // First, so that money which has already arrived isn't asked for again.
        callbacks.retryFailed();
        LocalDate today = clock.today();
        LocalDate horizon = today.plusDays(SubscriptionRulesEx.INVOICE_LEAD_DAYS);
        each(subscriptions.clinicsToAdvance(SubscriptionStatus.READ_ONLY, horizon, today), service::advance);
        each(subscriptions.clinicsToCharge(SubscriptionStatus.PAST_DUE), paymob::chargeDue);
        paymob.reportUnconfirmed();
    }

    private static void each(List<Long> clinicIds, Consumer<Long> action) {
        for (Long clinicId : clinicIds) {
            try {
                action.accept(clinicId);
            } catch (RuntimeException e) {
                LOG.error("Could not update the subscription of clinic {}", clinicId, e);
            }
        }
    }
}

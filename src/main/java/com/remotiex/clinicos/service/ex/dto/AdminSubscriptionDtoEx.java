package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.PaymobStatus;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SubscriptionEventType;
import com.remotiex.clinicos.service.ex.EntitlementEx;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * The owner's view plus the latest history and payments through Paymob, newest first. {@code neverPaid} decides
 * whether a trial can be extended.
 */
public record AdminSubscriptionDtoEx(
    SubscriptionDtoEx subscription,
    boolean neverPaid,
    List<Event> history,
    List<OnlinePayment> onlinePayments,
    List<Feature> features
) {
    /**
     * What the clinic has of one feature.
     *
     * @param counted it has a number; {@code maximum} is null for no limit
     * @param built false while the app can't do it yet
     * @param inUse null for a feature that isn't counted
     * @param exception why this clinic has something else than its package, or null
     */
    public record Feature(
        PlanFeature feature,
        boolean counted,
        boolean built,
        boolean enabled,
        Integer maximum,
        Long inUse,
        EntitlementEx.Source source,
        Exception exception
    ) {}

    /** @param lastDay null without an end */
    public record Exception(Long id, LocalDate lastDay, String reason, String createdBy) {}

    public record Event(Long id, SubscriptionEventType type, String detail, Instant at, String actor) {}

    /**
     * @param invoiceNumber empty when a card was being saved
     * @param transactionId what to look for in Paymob's dashboard; {@code reference} finds a payment without one
     * @param unconfirmed Paymob never said whether the card was charged: the team has to look
     */
    public record OnlinePayment(
        Long id,
        PaymobPurpose purpose,
        PaymobStatus status,
        BigDecimal amount,
        String invoiceNumber,
        String cardLastFour,
        String transactionId,
        String reference,
        String error,
        Instant startedAt,
        boolean needsRefund,
        boolean unconfirmed
    ) {}
}

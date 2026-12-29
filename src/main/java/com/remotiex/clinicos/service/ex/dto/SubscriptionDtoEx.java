package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * A clinic's subscription as its owner sees it.
 *
 * @param price what this clinic agreed to pay per billing interval, before VAT
 * @param coveredUntil the first day that is not covered
 * @param daysLeft days until then, 0 once it has passed
 * @param graceUntil the day an unpaid clinic becomes read-only, only while PAST_DUE
 * @param canChangePlan whether the owner may choose a plan themselves: only while nothing is paid for
 * @param plans what the owner can choose from
 * @param onlinePayment whether Paymob is set up
 * @param lastAttempt the latest payment through Paymob, whatever came of it, or null
 */
public record SubscriptionDtoEx(
    SubscriptionStatus status,
    SubscriptionPlanDtoEx plan,
    BigDecimal price,
    LocalDate coveredUntil,
    long daysLeft,
    LocalDate graceUntil,
    boolean cancelAtPeriodEnd,
    SubscriptionPlanDtoEx nextPlan,
    LocalDate nextPlanFrom,
    long doctors,
    long receptionists,
    boolean canChangePlan,
    List<SubscriptionPlanDtoEx> plans,
    List<SubscriptionInvoiceDtoEx> invoices,
    boolean onlinePayment,
    List<SubscriptionCardDtoEx> cards,
    PaymobAttemptDtoEx lastAttempt
) {}

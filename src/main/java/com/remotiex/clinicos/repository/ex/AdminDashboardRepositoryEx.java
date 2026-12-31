package com.remotiex.clinicos.repository.ex;

import static com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx.ENUMS;
import static com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx.READY;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** The management dashboard's figures, over all clinics. Totals only: nothing here names a clinic or a patient. */
@Repository
public interface AdminDashboardRepositoryEx extends JpaRepository<Clinic, Long> {
    String SUBSCRIPTION_STATUS = ENUMS + "SubscriptionStatus.";
    String EVENT = ENUMS + "SubscriptionEventType.";

    // --- Growth ---

    @Query("select count(c) from Clinic c where c.createdAt >= :from and c.createdAt < :to")
    long newClinics(@Param("from") Instant from, @Param("to") Instant to);

    @Query("select count(c) from Clinic c where c.createdAt >= :from and c.createdAt < :to and " + READY)
    long newClinicsReady(@Param("from") Instant from, @Param("to") Instant to);

    @Query(
        "select count(c) from Clinic c where c.createdAt >= :from and c.createdAt < :to " +
            "and exists (select 1 from BookingEvent e where e.clinic = c)"
    )
    long newClinicsBooked(@Param("from") Instant from, @Param("to") Instant to);

    /** Reads only the events of the period, from the index on (at, clinic). */
    @Query("select count(distinct e.clinic.id) from BookingEvent e where e.at >= :from and e.at < :to")
    long activeClinics(@Param("from") Instant from, @Param("to") Instant to);

    // --- Usage ---

    @Query(
        "select count(b) as bookings, " +
            "coalesce(sum(case when b.state = " +
            ENUMS +
            "BookingState.DONE then 1L else 0L end), 0L) as visits, " +
            "coalesce(sum(case when b.state = " +
            ENUMS +
            "BookingState.NO_SHOW then 1L else 0L end), 0L) as noShows, " +
            "coalesce(sum(case when b.state = " +
            ENUMS +
            "BookingState.DONE and exists (select 1 from Payment p where p.booking = b and p.amount > 0) then 1L else 0L end), 0L) " +
            "as paidVisits from Booking b where b.shiftInstance.date between :from and :to"
    )
    Bookings bookings(@Param("from") LocalDate from, @Param("to") LocalDate to);

    interface Bookings {
        long getBookings();
        long getVisits();
        long getNoShows();
        long getPaidVisits();
    }

    /** A payment belongs to the day of its first receipt and counts with its amount after corrections. */
    @Query(
        "select coalesce(sum(p.amount), 0) as amount, count(distinct p.clinic.id) as clinics from Receipt r join r.payment p " +
            "where r.version = 1 and p.amount > 0 and r.message.createdAt >= :from and r.message.createdAt < :to"
    )
    Recorded recorded(@Param("from") Instant from, @Param("to") Instant to);

    interface Recorded {
        BigDecimal getAmount();
        long getClinics();
    }

    // --- Revenue ---

    @Query(
        "select v as version, s.status as status, count(s) as clinics, sum(s.annualRevenue) as annualRevenue " +
            "from ClinicSubscription s left join s.planVersion v group by v, s.status"
    )
    List<PlanCount> planCounts();

    interface PlanCount {
        /** Null for clinics that haven't chosen a package. */
        SubscriptionPlanVersion getVersion();
        SubscriptionStatus getStatus();
        long getClinics();
        BigDecimal getAnnualRevenue();
    }

    /**
     * What each clinic paid us a year just before a moment, without those that paid nothing. The ids of a subscription's
     * events follow the order in which they happened, because it is locked while it changes.
     */
    @Query(
        "select e.subscription.id as subscriptionId, e.annualRevenue as annualRevenue from SubscriptionEvent e " +
            "where e.annualRevenue > 0 and e.id in " +
            "(select max(last.id) from SubscriptionEvent last where last.at < :before group by last.subscription.id)"
    )
    List<Worth> worthBefore(@Param("before") Instant before);

    interface Worth {
        Long getSubscriptionId();
        BigDecimal getAnnualRevenue();
    }

    /** A payment through Paymob keeps the number of its transaction, which finds the refund. */
    @Query(
        "select coalesce(sum(p.amount), 0) from SubscriptionPayment p where p.recordedAt >= :from and p.recordedAt < :to " +
            "and not exists (select 1 from PaymobAttempt a where a.invoice = p.invoice and a.paymobTransactionId = p.reference " +
            "and a.status = " +
            ENUMS +
            "PaymobStatus.REFUNDED)"
    )
    BigDecimal received(@Param("from") Instant from, @Param("to") Instant to);

    @Query(
        "select coalesce(sum(i.totalAmount), 0) as amount, count(distinct i.subscription.id) as clinics from SubscriptionInvoice i " +
            "where i.status = " +
            ENUMS +
            "SubscriptionInvoiceStatus.OPEN and i.kind = " +
            ENUMS +
            "SubscriptionInvoiceKind.RENEWAL and i.periodStart <= :today " +
            "and exists (select 1 from SubscriptionInvoice paid where paid.subscription = i.subscription and paid.status = " +
            ENUMS +
            "SubscriptionInvoiceStatus.PAID)"
    )
    Unpaid unpaid(@Param("today") LocalDate today);

    interface Unpaid {
        BigDecimal getAmount();
        long getClinics();
    }

    @Query(
        "select count(e) from SubscriptionEvent e where e.type = " +
            EVENT +
            "STARTED and e.status = " +
            SUBSCRIPTION_STATUS +
            "TRIALING and e.at >= :from and e.at < :to"
    )
    long trialsStarted(@Param("from") Instant from, @Param("to") Instant to);

    @Query(
        "select count(s) from ClinicSubscription s where exists (select 1 from SubscriptionEvent t where t.subscription = s and t.type = " +
            EVENT +
            "STARTED and t.status = " +
            SUBSCRIPTION_STATUS +
            "TRIALING) and exists (select 1 from SubscriptionPayment p where p.invoice.subscription = s " +
            "and p.recordedAt >= :from and p.recordedAt < :to) " +
            "and not exists (select 1 from SubscriptionPayment p where p.invoice.subscription = s and p.recordedAt < :from)"
    )
    long trialsConverted(@Param("from") Instant from, @Param("to") Instant to);

    /** Without the charge that checks a new card: it pays for nothing. */
    @Query(
        "select count(a) as payments, count(distinct a.subscription.id) as clinics from PaymobAttempt a where a.status = " +
            ENUMS +
            "PaymobStatus.DECLINED and a.purpose <> " +
            ENUMS +
            "PaymobPurpose.SAVE_CARD and a.startedAt >= :from and a.startedAt < :to"
    )
    Failed failedPayments(@Param("from") Instant from, @Param("to") Instant to);

    interface Failed {
        long getPayments();
        long getClinics();
    }

    @Query(
        "select count(s) from ClinicSubscription s where s.cancelAtPeriodEnd = true and exists (select 1 from SubscriptionEvent e " +
            "where e.subscription = s and e.type = " +
            EVENT +
            "CANCELLED and e.at >= :from and e.at < :to)"
    )
    long cancelled(@Param("from") Instant from, @Param("to") Instant to);
}

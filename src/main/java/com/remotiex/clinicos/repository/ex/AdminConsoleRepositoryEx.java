package com.remotiex.clinicos.repository.ex;

import static com.remotiex.clinicos.repository.ex.SetupProgressRepositoryEx.*;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Queries of the ClinicOS team's console. They read across clinics on purpose: never call them from a clinic's own
 * path. They return counts and dates, never a patient's name, phone or visit details.
 */
@Repository
public interface AdminConsoleRepositoryEx extends JpaRepository<Clinic, Long> {
    /** Set up, old enough to judge, and nothing happened to any booking since the cutoff. */
    String IDLE = READY + " and c.createdAt < :cutoff and not exists (select 1 from BookingEvent e where e.clinic = c and e.at >= :cutoff)";

    String LAST_ACTIVITY = "(select max(e.at) from BookingEvent e where e.clinic = c)";

    /**
     * The opposite of READY, written out because brackets are too expensive to parse. "and" goes before "or", so each
     * part repeats the filter.
     */
    String UNFINISHED =
        ":filter = 'SETUP_UNFINISHED' and not " +
        HAS_SERVICE +
        " or :filter = 'SETUP_UNFINISHED' and not " +
        HAS_SHIFT +
        " or :filter = 'SETUP_UNFINISHED' and not " +
        HAS_DOCTOR +
        " or :filter = 'SETUP_UNFINISHED' and " +
        HAS_DOCTOR_WITHOUT_PAY;

    String OWNER = "exists (select 1 from ClinicMember o where o.clinic = c and o.role = " + ENUMS + "MemberRole.OWNER and ";

    /** @param filter a name of {@code AdminClinicFilterEx}. */
    @Query(
        "select k from Clinic k where k.id in (select c.id from Clinic c where :q = '' " +
            "or lower(c.name) like lower(concat('%', :q, '%')) " +
            "or lower(c.slug) like lower(concat('%', :q, '%')) " +
            "or lower(c.specialty) like lower(concat('%', :q, '%')) " +
            "or lower(c.address) like lower(concat('%', :q, '%')) " +
            "or c.phone like concat('%', :q, '%') " +
            "or c.whatsappNumber like concat('%', :q, '%') " +
            "or " +
            OWNER +
            "lower(o.userProfile.fullName) like lower(concat('%', :q, '%'))) " +
            "or " +
            OWNER +
            "o.userProfile.phone like concat('%', :q, '%'))) " +
            "and k.id in (select c.id from Clinic c where :filter = 'ALL' or :filter = 'READY' and " +
            READY +
            " or " +
            UNFINISHED +
            " or :filter = 'IDLE' and " +
            IDLE +
            ") order by k.id desc"
    )
    Page<Clinic> search(@Param("q") String q, @Param("filter") String filter, @Param("cutoff") Instant cutoff, Pageable page);

    @Query(
        "select c.id as clinicId, " +
            "case when " +
            HAS_DOCTOR +
            " then true else false end as doctor, " +
            "case when " +
            HAS_SERVICE +
            " then true else false end as services, " +
            "case when " +
            HAS_SHIFT +
            " then true else false end as shifts, " +
            "case when " +
            HAS_PAY +
            " then true else false end as pay, " +
            LAST_ACTIVITY +
            " as lastActivityAt from Clinic c where c.id in :ids"
    )
    List<ClinicProgress> progressOf(@Param("ids") Collection<Long> ids);

    interface ClinicProgress {
        Long getClinicId();
        boolean getDoctor();
        boolean getServices();
        boolean getShifts();
        boolean getPay();
        Instant getLastActivityAt();
    }

    // --- Needs attention ---

    @Query(
        "select c.id as clinicId, c.name as clinicName, 1L as total, c.createdAt as since from Clinic c where not " +
            HAS_SERVICE +
            " or not " +
            HAS_SHIFT +
            " or not " +
            HAS_DOCTOR +
            " or " +
            HAS_DOCTOR_WITHOUT_PAY
    )
    List<ClinicIssue> setupUnfinished();

    @Query("select c.id as clinicId, c.name as clinicName, 1L as total, " + LAST_ACTIVITY + " as since from Clinic c where " + IDLE)
    List<ClinicIssue> idle(@Param("cutoff") Instant cutoff);

    /** Unpaid and still in the days of grace: the ones a call can still help. */
    @Query(
        "select c.id as clinicId, c.name as clinicName, s.coveredUntil as day " +
            "from ClinicSubscription s join s.clinic c where s.status = " +
            ENUMS +
            "SubscriptionStatus.PAST_DUE"
    )
    List<UnpaidSubscription> unpaidSubscriptions();

    @Query(
        "select c.id as clinicId, c.name as clinicName, count(a) as total, min(a.startedAt) as since " +
            "from PaymobAttempt a join a.subscription s join s.clinic c where a.needsRefund = true group by c.id, c.name"
    )
    List<ClinicIssue> refundsNeeded();

    /** Charges of a saved card without a result since {@code cutoff}. */
    @Query(
        "select c.id as clinicId, c.name as clinicName, count(a) as total, min(a.startedAt) as since " +
            "from PaymobAttempt a join a.subscription s join s.clinic c where a.status = " +
            ENUMS +
            "PaymobStatus.PENDING and a.purpose = " +
            ENUMS +
            "PaymobPurpose.CARD_CHARGE and a.startedAt < :cutoff group by c.id, c.name"
    )
    List<ClinicIssue> unconfirmedCharges(@Param("cutoff") Instant cutoff);

    interface UnpaidSubscription {
        Long getClinicId();
        String getClinicName();
        LocalDate getDay();
    }

    @Query(
        "select c.id as clinicId, c.name as clinicName, count(p) as total, min(p.createdAt) as since " +
            "from PaymentComplaint p join p.clinic c where p.status = " +
            ENUMS +
            "ComplaintStatus.OPEN group by c.id, c.name"
    )
    List<ClinicIssue> openComplaints();

    @Query(
        "select c.id as clinicId, c.name as clinicName, count(d) as total, max(d.date) as day " +
            "from DayClose d join d.clinic c where d.discrepancy <> 0 and d.date >= :from group by c.id, c.name"
    )
    List<ClinicCashDifference> cashDifferences(@Param("from") LocalDate from);

    interface ClinicIssue {
        Long getClinicId();
        String getClinicName();
        long getTotal();
        Instant getSince();
    }

    interface ClinicCashDifference {
        Long getClinicId();
        String getClinicName();
        long getTotal();
        LocalDate getDay();
    }

    // --- One clinic's activity ---

    @Query(
        "select b.shiftInstance.date as day, count(b) as bookings, " +
            "sum(case when b.state = " +
            ENUMS +
            "BookingState.DONE then 1L else 0L end) as visits, " +
            "sum(case when b.state = " +
            ENUMS +
            "BookingState.NO_SHOW then 1L else 0L end) as noShows " +
            "from Booking b where b.clinic.id = :clinicId and b.shiftInstance.date between :from and :to group by b.shiftInstance.date"
    )
    List<BookingDay> bookingsPerDay(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    interface BookingDay {
        LocalDate getDay();
        long getBookings();
        long getVisits();
        long getNoShows();
    }

    /** When each payment was recorded. Its first receipt tells; the ledger would count a corrected payment twice. */
    @Query(
        "select r.message.createdAt from Receipt r where r.clinic.id = :clinicId and r.version = 1 " +
            "and r.message.createdAt >= :from and r.message.createdAt < :to"
    )
    List<Instant> paymentTimes(@Param("clinicId") Long clinicId, @Param("from") Instant from, @Param("to") Instant to);

    @Query(
        value = "select a from AuditLog a left join fetch a.actorUser where a.clinic.id = :clinicId order by a.id desc",
        countQuery = "select count(a) from AuditLog a where a.clinic.id = :clinicId"
    )
    Page<AuditLog> auditOf(@Param("clinicId") Long clinicId, Pageable page);

    // --- Messages ---

    @Query(
        "select c.id as clinicId, c.name as clinicName, m.status as status, count(m) as total " +
            "from ClinicMessage m join m.clinic c where m.createdAt >= :from and m.createdAt < :to group by c.id, c.name, m.status"
    )
    List<MessageCount> messageCounts(@Param("from") Instant from, @Param("to") Instant to);

    interface MessageCount {
        Long getClinicId();
        String getClinicName();
        MessageStatus getStatus();
        long getTotal();
    }
}

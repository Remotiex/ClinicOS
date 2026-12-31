package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Bookings/visits — one row moving through the 12-state machine. All queries are clinic-scoped. */
@Repository
public interface BookingRepositoryEx extends JpaRepository<Booking, Long> {
    /** Offline idempotency: the same clientId must never create two bookings. */
    Optional<Booking> findOneByClientId(UUID clientId);

    @EntityGraph(attributePaths = { "profile", "visitTypeService" })
    Optional<Booking> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /**
     * The visit, locked until the transaction ends. Everything that changes what a visit owes takes this lock,
     * so a service can't be added while the desk is taking the payment or closing the visit.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id and b.clinic.id = :clinicId")
    Optional<Booking> findOneForBilling(@Param("id") Long id, @Param("clinicId") Long clinicId);

    /** The live queue: number is fixed, position is mutable (skip/return). */
    @EntityGraph(attributePaths = { "profile", "account", "visitTypeService" })
    List<Booking> findByShiftInstance_IdOrderByQueuePositionAscQueueNumberAsc(Long shiftInstanceId);

    /** Booked for a day and never arrived. A visit with a payment is left to the desk. */
    @EntityGraph(attributePaths = { "profile", "shiftInstance.template", "shiftInstance.doctorMember.userProfile" })
    @Query(
        "select b from Booking b where b.clinic.id = :clinicId and b.shiftInstance.date = :date and b.state = :state " +
            "and (select coalesce(sum(p.amount), 0) from Payment p where p.booking = b) = 0 " +
            "order by b.shiftInstance.startTime, b.queueNumber, b.id"
    )
    List<Booking> findNotArrived(@Param("clinicId") Long clinicId, @Param("date") LocalDate date, @Param("state") BookingState state);

    @EntityGraph(attributePaths = { "profile", "account", "visitTypeService.doctorMember" })
    List<Booking> findByShiftInstance_IdAndStateInOrderByQueueNumberAsc(Long shiftInstanceId, Collection<BookingState> states);

    boolean existsByShiftInstance_IdAndStateIn(Long shiftInstanceId, Collection<BookingState> states);

    /** The patient's own page. The token is the credential. */
    @EntityGraph(
        attributePaths = {
            "clinic",
            "shiftInstance.template",
            "shiftInstance.doctorMember.userProfile",
            "visitTypeService",
            "policyVersion",
        }
    )
    Optional<Booking> findOneByPublicToken(String publicToken);

    /** FR-09 duplicate protection: same person, same shift, still live. */
    boolean existsByShiftInstance_IdAndProfile_IdAndStateIn(Long shiftInstanceId, Long profileId, Collection<BookingState> states);

    @Query("select coalesce(max(b.queuePosition), 0) from Booking b where b.shiftInstance.id = :shiftInstanceId")
    Integer maxQueuePosition(@Param("shiftInstanceId") Long shiftInstanceId);

    // --- SLOTS mode (FR-03) ---

    /** Live bookings per shift — for SLOTS, a cancellation frees the slot, so seats are COUNTED, not burnt. */
    @Query(
        "select b.shiftInstance.id as shiftInstanceId, count(b) as total from Booking b " +
            "where b.shiftInstance.id in :shiftInstanceIds and b.state in :states " +
            "group by b.shiftInstance.id"
    )
    List<ShiftBookingCount> countLiveByShiftInstanceIds(
        @Param("shiftInstanceIds") Collection<Long> shiftInstanceIds,
        @Param("states") Collection<BookingState> states
    );

    /** Who holds each slot right now (cancelled bookings have released theirs ⇒ queueNumber is null). */
    @EntityGraph(attributePaths = "profile")
    List<Booking> findByShiftInstance_IdAndQueueNumberIsNotNullAndStateIn(Long shiftInstanceId, Collection<BookingState> states);

    interface ShiftBookingCount {
        Long getShiftInstanceId();
        long getTotal();
    }

    /** Lowest position still waiting — a returning patient is inserted just before it (priority next). */
    @Query(
        "select min(b.queuePosition) from Booking b where b.shiftInstance.id = :shiftInstanceId and b.state = :state and b.isSkipped = false"
    )
    Integer minQueuePositionInState(@Param("shiftInstanceId") Long shiftInstanceId, @Param("state") BookingState state);

    // --- Patient record: visit history + the no-show badge (FR-26, FR-40) ---

    /** One booking row of a patient's history, newest first. */
    @EntityGraph(attributePaths = { "shiftInstance", "visitTypeService" })
    List<Booking> findByClinic_IdAndProfile_IdOrderByIdDesc(Long clinicId, Long profileId);

    long countByClinic_IdAndProfile_IdAndState(Long clinicId, Long profileId, BookingState state);

    long countByClinic_IdAndProfile_Id(Long clinicId, Long profileId);

    @Query(
        "select max(b.shiftInstance.date) from Booking b where b.clinic.id = :clinicId and b.profile.id = :profileId and b.state = :state"
    )
    LocalDate lastVisitDate(@Param("clinicId") Long clinicId, @Param("profileId") Long profileId, @Param("state") BookingState state);

    /** Grouped aggregates for a page of search results — avoids an N+1 per row. */
    @Query(
        "select b.profile.id as profileId, count(b) as total from Booking b " +
            "where b.clinic.id = :clinicId and b.profile.id in :profileIds and b.state = :state " +
            "group by b.profile.id"
    )
    List<ProfileStateCount> countByProfileAndState(
        @Param("clinicId") Long clinicId,
        @Param("profileIds") Collection<Long> profileIds,
        @Param("state") BookingState state
    );

    @Query(
        "select b.profile.id as profileId, count(b) as total from Booking b " +
            "where b.clinic.id = :clinicId and b.profile.id in :profileIds " +
            "group by b.profile.id"
    )
    List<ProfileStateCount> countByProfile(@Param("clinicId") Long clinicId, @Param("profileIds") Collection<Long> profileIds);

    @Query(
        "select b.profile.id as profileId, max(b.shiftInstance.date) as lastVisit from Booking b " +
            "where b.clinic.id = :clinicId and b.profile.id in :profileIds and b.state = :state " +
            "group by b.profile.id"
    )
    List<ProfileLastVisit> lastVisitByProfile(
        @Param("clinicId") Long clinicId,
        @Param("profileIds") Collection<Long> profileIds,
        @Param("state") BookingState state
    );

    interface ProfileStateCount {
        Long getProfileId();
        long getTotal();
    }

    interface ProfileLastVisit {
        Long getProfileId();
        LocalDate getLastVisit();
    }

    // --- Owner dashboard (F1: FR-22, FR-51) — bucketed by shiftInstance.date (already clinic-local) ---

    /** Clinic-wide visit/no-show counts for the dashboard's headline no-show rate. */
    long countByClinic_IdAndStateAndShiftInstance_DateBetween(Long clinicId, BookingState state, LocalDate from, LocalDate to);

    /** Per-doctor daily visit counts (state=DONE) for the per-doctor trend series. */
    @Query(
        "select b.shiftInstance.doctorMember.id as doctorMemberId, b.shiftInstance.date as date, count(b) as total " +
            "from Booking b " +
            "where b.clinic.id = :clinicId and b.state = :state and b.shiftInstance.date between :from and :to " +
            "and b.shiftInstance.doctorMember is not null " +
            "group by b.shiftInstance.doctorMember.id, b.shiftInstance.date"
    )
    List<DoctorDayCount> visitsByDoctorAndDate(
        @Param("clinicId") Long clinicId,
        @Param("state") BookingState state,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    interface DoctorDayCount {
        Long getDoctorMemberId();
        LocalDate getDate();
        long getTotal();
    }
}

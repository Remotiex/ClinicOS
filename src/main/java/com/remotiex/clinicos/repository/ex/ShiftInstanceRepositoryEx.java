package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ShiftInstance;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Dated shift occurrences, plus the race-free queue-number assignment (FR-48). */
@Repository
public interface ShiftInstanceRepositoryEx extends JpaRepository<ShiftInstance, Long> {
    /** Idempotent materialization: unique(template_id, date) makes this at-most-one. */
    Optional<ShiftInstance> findOneByTemplate_IdAndDate(Long templateId, LocalDate date);

    @EntityGraph(attributePaths = { "doctorMember", "template" })
    List<ShiftInstance> findByClinic_IdAndDateBetweenOrderByDateAscStartTimeAsc(Long clinicId, LocalDate from, LocalDate to);

    @EntityGraph(attributePaths = { "doctorMember", "template" })
    Optional<ShiftInstance> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** The shift, locked until the transaction ends. The caller has checked which clinic it belongs to. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShiftInstance s where s.id = :id")
    ShiftInstance lock(@Param("id") Long id);

    /**
     * Atomically claim the next queue number, refusing to exceed capacity.
     * Single statement ⇒ the row lock makes it race-free across all booking channels (FR-48).
     *
     * <p><b>Capacity is measured against live seats, not against the counter.</b> The counter
     * ({@code next_queue_number}) is only a number <i>dispenser</i>: it always moves forward and its
     * numbers are never reused, which is what keeps نمرة values unique and sequential. It is NOT a
     * seat count — a cancelled booking spends its number but gives back its seat. Gating on
     * {@code next_queue_number <= capacity} (the old rule) conflated the two and permanently bricked a
     * shift: 20 bookings + 1 cancellation left 19 patients and no way to ever take a 20th, because the
     * counter had already run past capacity. FR-24/FR-42 require the freed seat to be re-bookable.
     *
     * <p>Race-safety is unchanged and was verified against InnoDB. The {@code UPDATE} X-locks the
     * shift_instance row, so concurrent bookers serialize on it; the subquery over {@code booking} is a
     * <i>current</i> read (MySQL uses locking reads for subqueries inside DML), so the loser
     * re-evaluates the predicate <b>after</b> the winner commits, sees the winner's row, and gets 0.
     * Two receptionists racing for the last seat therefore still produce exactly one winner.
     *
     * @param seatConsumingStates {@link com.remotiex.clinicos.service.ex.util.BookingStateMachineEx#seatConsumingStateNames()}
     * @return 1 if a number was claimed, 0 if the shift is FULL (⇒ offer the waitlist).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        value = """
        UPDATE shift_instance si
           SET si.next_queue_number = si.next_queue_number + 1
         WHERE si.id = :id
           AND (SELECT COUNT(*) FROM booking b
                 WHERE b.shift_instance_id = :id
                   AND b.state IN (:seatConsumingStates)) < si.capacity
        """,
        nativeQuery = true
    )
    int claimQueueNumberWithinCapacity(
        @Param("id") Long shiftInstanceId,
        @Param("seatConsumingStates") java.util.Collection<String> seatConsumingStates
    );

    /** Overbook / emergency insert (FR-08): bypasses the capacity check. Always succeeds. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE shift_instance SET next_queue_number = next_queue_number + 1 WHERE id = :id", nativeQuery = true)
    int claimQueueNumberOverbook(@Param("id") Long shiftInstanceId);

    /**
     * Read the counter back inside the SAME transaction that claimed it. Our UPDATE holds the row
     * lock until commit, so no other transaction can move it in between — the number we claimed is
     * therefore {@code readNextQueueNumber() - 1}.
     */
    @Query(value = "SELECT next_queue_number FROM shift_instance WHERE id = :id", nativeQuery = true)
    Integer readNextQueueNumber(@Param("id") Long shiftInstanceId);
}

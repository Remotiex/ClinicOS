package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ShiftInstance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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

    /**
     * Atomically claim the next queue number, refusing to exceed capacity.
     * Single statement ⇒ the row lock makes it race-free across all booking channels.
     *
     * @return 1 if a number was claimed, 0 if the shift is FULL (⇒ offer the waitlist).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        value = "UPDATE shift_instance SET next_queue_number = next_queue_number + 1 WHERE id = :id AND next_queue_number <= capacity",
        nativeQuery = true
    )
    int claimQueueNumberWithinCapacity(@Param("id") Long shiftInstanceId);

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

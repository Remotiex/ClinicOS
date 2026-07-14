package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.DayClose;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DayCloseRepositoryEx extends JpaRepository<DayClose, Long> {
    Optional<DayClose> findOneByClinic_IdAndDate(Long clinicId, LocalDate date);

    /** Owner dashboard (F1: FR-51) — every close in range, so the FE can surface non-zero discrepancies. */
    List<DayClose> findByClinic_IdAndDateBetweenOrderByDateAsc(Long clinicId, LocalDate from, LocalDate to);
}

package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.DayClose;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DayCloseRepositoryEx extends JpaRepository<DayClose, Long> {
    Optional<DayClose> findOneByClinic_IdAndDate(Long clinicId, LocalDate date);
}

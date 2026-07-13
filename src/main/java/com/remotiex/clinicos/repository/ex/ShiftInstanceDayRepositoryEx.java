package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ShiftInstance;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Day-close needs the day's shifts (to accrue shift rent and close them). */
@Repository
public interface ShiftInstanceDayRepositoryEx extends JpaRepository<ShiftInstance, Long> {
    @EntityGraph(attributePaths = { "doctorMember" })
    List<ShiftInstance> findByClinic_IdAndDate(Long clinicId, LocalDate date);
}

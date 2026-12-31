package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ShiftTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) repository for shift templates. All queries are clinic-scoped. */
@Repository
public interface ShiftTemplateRepositoryEx extends JpaRepository<ShiftTemplate, Long> {
    @EntityGraph(attributePaths = "doctorMember")
    List<ShiftTemplate> findByClinic_IdOrderByWeekdayAscStartTimeAsc(Long clinicId);

    @EntityGraph(attributePaths = "doctorMember")
    List<ShiftTemplate> findByClinic_IdAndDoctorMember_IdOrderByWeekdayAscStartTimeAsc(Long clinicId, Long doctorMemberId);

    Optional<ShiftTemplate> findOneByIdAndClinic_Id(Long id, Long clinicId);

    boolean existsByClinic_Id(Long clinicId);

    boolean existsByDoctorMember_IdAndActiveIsTrue(Long doctorMemberId);
}

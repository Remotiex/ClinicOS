package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ServiceItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) repository for the clinic price list. All queries are clinic-scoped. */
@Repository
public interface ServiceItemRepositoryEx extends JpaRepository<ServiceItem, Long> {
    @EntityGraph(attributePaths = "doctorMember")
    List<ServiceItem> findByClinic_IdOrderByIdAsc(Long clinicId);

    @EntityGraph(attributePaths = "doctorMember")
    List<ServiceItem> findByClinic_IdAndDoctorMember_IdOrderByIdAsc(Long clinicId, Long doctorMemberId);

    Optional<ServiceItem> findOneByIdAndClinic_Id(Long id, Long clinicId);

    boolean existsByClinic_Id(Long clinicId);
}

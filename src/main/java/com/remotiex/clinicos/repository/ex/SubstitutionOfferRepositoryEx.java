package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubstitutionOffer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubstitutionOfferRepositoryEx extends JpaRepository<SubstitutionOffer, Long> {
    @EntityGraph(attributePaths = { "booking.profile", "booking.account" })
    List<SubstitutionOffer> findByShiftInstance_IdOrderByIdAsc(Long shiftInstanceId);

    Optional<SubstitutionOffer> findOneByIdAndShiftInstance_IdAndClinic_Id(Long id, Long shiftInstanceId, Long clinicId);
}

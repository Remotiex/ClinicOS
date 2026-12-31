package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.FeatureSwitch;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link FeatureSwitch}. */
@Repository
public interface FeatureSwitchRepositoryEx extends JpaRepository<FeatureSwitch, Long> {
    Optional<FeatureSwitch> findOneByFeature(PlanFeature feature);

    /** Features whose switch keeps them from this clinic. */
    @Query(
        "select s.feature from FeatureSwitch s where s.mode = com.remotiex.clinicos.domain.enumeration.SwitchMode.OFF or " +
            "(s.mode = com.remotiex.clinicos.domain.enumeration.SwitchMode.CHOSEN and not exists " +
            "(select 1 from FeatureSwitchClinic c where c.featureSwitch = s and c.clinic.id = :clinicId))"
    )
    List<PlanFeature> offFor(@Param("clinicId") Long clinicId);
}

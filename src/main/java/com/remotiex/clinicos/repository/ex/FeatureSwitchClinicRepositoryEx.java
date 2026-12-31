package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.FeatureSwitchClinic;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link FeatureSwitchClinic}. */
@Repository
public interface FeatureSwitchClinicRepositoryEx extends JpaRepository<FeatureSwitchClinic, Long> {
    @Query("select c from FeatureSwitchClinic c join fetch c.clinic join fetch c.featureSwitch order by c.clinic.name")
    List<FeatureSwitchClinic> findAllWithClinic();

    @Modifying(flushAutomatically = true)
    @Query("delete from FeatureSwitchClinic c where c.featureSwitch.id = :switchId")
    void deleteBySwitch(@Param("switchId") Long switchId);
}

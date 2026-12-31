package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.FeatureSwitchClinic;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the FeatureSwitchClinic entity.
 */
@Repository
public interface FeatureSwitchClinicRepository extends JpaRepository<FeatureSwitchClinic, Long> {
    default Optional<FeatureSwitchClinic> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<FeatureSwitchClinic> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<FeatureSwitchClinic> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select featureSwitchClinic from FeatureSwitchClinic featureSwitchClinic left join fetch featureSwitchClinic.clinic",
        countQuery = "select count(featureSwitchClinic) from FeatureSwitchClinic featureSwitchClinic"
    )
    Page<FeatureSwitchClinic> findAllWithToOneRelationships(Pageable pageable);

    @Query("select featureSwitchClinic from FeatureSwitchClinic featureSwitchClinic left join fetch featureSwitchClinic.clinic")
    List<FeatureSwitchClinic> findAllWithToOneRelationships();

    @Query(
        "select featureSwitchClinic from FeatureSwitchClinic featureSwitchClinic left join fetch featureSwitchClinic.clinic where featureSwitchClinic.id =:id"
    )
    Optional<FeatureSwitchClinic> findOneWithToOneRelationships(@Param("id") Long id);
}

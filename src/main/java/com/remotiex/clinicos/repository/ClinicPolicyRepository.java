package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ClinicPolicy;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ClinicPolicy entity.
 */
@Repository
public interface ClinicPolicyRepository extends JpaRepository<ClinicPolicy, Long> {
    default Optional<ClinicPolicy> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ClinicPolicy> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ClinicPolicy> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select clinicPolicy from ClinicPolicy clinicPolicy left join fetch clinicPolicy.clinic",
        countQuery = "select count(clinicPolicy) from ClinicPolicy clinicPolicy"
    )
    Page<ClinicPolicy> findAllWithToOneRelationships(Pageable pageable);

    @Query("select clinicPolicy from ClinicPolicy clinicPolicy left join fetch clinicPolicy.clinic")
    List<ClinicPolicy> findAllWithToOneRelationships();

    @Query("select clinicPolicy from ClinicPolicy clinicPolicy left join fetch clinicPolicy.clinic where clinicPolicy.id =:id")
    Optional<ClinicPolicy> findOneWithToOneRelationships(@Param("id") Long id);
}

package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.EntitlementOverride;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EntitlementOverride entity.
 */
@Repository
public interface EntitlementOverrideRepository extends JpaRepository<EntitlementOverride, Long> {
    default Optional<EntitlementOverride> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<EntitlementOverride> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<EntitlementOverride> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select entitlementOverride from EntitlementOverride entitlementOverride left join fetch entitlementOverride.clinic",
        countQuery = "select count(entitlementOverride) from EntitlementOverride entitlementOverride"
    )
    Page<EntitlementOverride> findAllWithToOneRelationships(Pageable pageable);

    @Query("select entitlementOverride from EntitlementOverride entitlementOverride left join fetch entitlementOverride.clinic")
    List<EntitlementOverride> findAllWithToOneRelationships();

    @Query(
        "select entitlementOverride from EntitlementOverride entitlementOverride left join fetch entitlementOverride.clinic where entitlementOverride.id =:id"
    )
    Optional<EntitlementOverride> findOneWithToOneRelationships(@Param("id") Long id);
}

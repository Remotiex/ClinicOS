package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ExternalLocation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ExternalLocation entity.
 */
@Repository
public interface ExternalLocationRepository extends JpaRepository<ExternalLocation, Long> {
    default Optional<ExternalLocation> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ExternalLocation> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ExternalLocation> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select externalLocation from ExternalLocation externalLocation left join fetch externalLocation.ownerProfile",
        countQuery = "select count(externalLocation) from ExternalLocation externalLocation"
    )
    Page<ExternalLocation> findAllWithToOneRelationships(Pageable pageable);

    @Query("select externalLocation from ExternalLocation externalLocation left join fetch externalLocation.ownerProfile")
    List<ExternalLocation> findAllWithToOneRelationships();

    @Query(
        "select externalLocation from ExternalLocation externalLocation left join fetch externalLocation.ownerProfile where externalLocation.id =:id"
    )
    Optional<ExternalLocation> findOneWithToOneRelationships(@Param("id") Long id);
}

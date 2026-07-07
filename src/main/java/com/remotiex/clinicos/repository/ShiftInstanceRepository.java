package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ShiftInstance;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ShiftInstance entity.
 */
@Repository
public interface ShiftInstanceRepository extends JpaRepository<ShiftInstance, Long>, JpaSpecificationExecutor<ShiftInstance> {
    default Optional<ShiftInstance> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ShiftInstance> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ShiftInstance> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select shiftInstance from ShiftInstance shiftInstance left join fetch shiftInstance.clinic",
        countQuery = "select count(shiftInstance) from ShiftInstance shiftInstance"
    )
    Page<ShiftInstance> findAllWithToOneRelationships(Pageable pageable);

    @Query("select shiftInstance from ShiftInstance shiftInstance left join fetch shiftInstance.clinic")
    List<ShiftInstance> findAllWithToOneRelationships();

    @Query("select shiftInstance from ShiftInstance shiftInstance left join fetch shiftInstance.clinic where shiftInstance.id =:id")
    Optional<ShiftInstance> findOneWithToOneRelationships(@Param("id") Long id);
}

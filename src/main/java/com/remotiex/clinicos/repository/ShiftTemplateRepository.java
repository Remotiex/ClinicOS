package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ShiftTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ShiftTemplate entity.
 */
@Repository
public interface ShiftTemplateRepository extends JpaRepository<ShiftTemplate, Long> {
    default Optional<ShiftTemplate> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ShiftTemplate> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ShiftTemplate> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select shiftTemplate from ShiftTemplate shiftTemplate left join fetch shiftTemplate.clinic",
        countQuery = "select count(shiftTemplate) from ShiftTemplate shiftTemplate"
    )
    Page<ShiftTemplate> findAllWithToOneRelationships(Pageable pageable);

    @Query("select shiftTemplate from ShiftTemplate shiftTemplate left join fetch shiftTemplate.clinic")
    List<ShiftTemplate> findAllWithToOneRelationships();

    @Query("select shiftTemplate from ShiftTemplate shiftTemplate left join fetch shiftTemplate.clinic where shiftTemplate.id =:id")
    Optional<ShiftTemplate> findOneWithToOneRelationships(@Param("id") Long id);
}

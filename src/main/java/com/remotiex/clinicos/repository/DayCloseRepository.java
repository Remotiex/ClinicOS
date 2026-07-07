package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.DayClose;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DayClose entity.
 */
@Repository
public interface DayCloseRepository extends JpaRepository<DayClose, Long> {
    default Optional<DayClose> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<DayClose> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<DayClose> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select dayClose from DayClose dayClose left join fetch dayClose.clinic",
        countQuery = "select count(dayClose) from DayClose dayClose"
    )
    Page<DayClose> findAllWithToOneRelationships(Pageable pageable);

    @Query("select dayClose from DayClose dayClose left join fetch dayClose.clinic")
    List<DayClose> findAllWithToOneRelationships();

    @Query("select dayClose from DayClose dayClose left join fetch dayClose.clinic where dayClose.id =:id")
    Optional<DayClose> findOneWithToOneRelationships(@Param("id") Long id);
}

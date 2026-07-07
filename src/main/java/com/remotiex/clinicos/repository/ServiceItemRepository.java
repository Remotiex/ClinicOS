package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ServiceItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ServiceItem entity.
 */
@Repository
public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    default Optional<ServiceItem> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ServiceItem> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ServiceItem> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select serviceItem from ServiceItem serviceItem left join fetch serviceItem.clinic",
        countQuery = "select count(serviceItem) from ServiceItem serviceItem"
    )
    Page<ServiceItem> findAllWithToOneRelationships(Pageable pageable);

    @Query("select serviceItem from ServiceItem serviceItem left join fetch serviceItem.clinic")
    List<ServiceItem> findAllWithToOneRelationships();

    @Query("select serviceItem from ServiceItem serviceItem left join fetch serviceItem.clinic where serviceItem.id =:id")
    Optional<ServiceItem> findOneWithToOneRelationships(@Param("id") Long id);
}

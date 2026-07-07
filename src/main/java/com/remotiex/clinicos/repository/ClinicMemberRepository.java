package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ClinicMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ClinicMember entity.
 */
@Repository
public interface ClinicMemberRepository extends JpaRepository<ClinicMember, Long> {
    default Optional<ClinicMember> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ClinicMember> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ClinicMember> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select clinicMember from ClinicMember clinicMember left join fetch clinicMember.clinic left join fetch clinicMember.userProfile",
        countQuery = "select count(clinicMember) from ClinicMember clinicMember"
    )
    Page<ClinicMember> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select clinicMember from ClinicMember clinicMember left join fetch clinicMember.clinic left join fetch clinicMember.userProfile"
    )
    List<ClinicMember> findAllWithToOneRelationships();

    @Query(
        "select clinicMember from ClinicMember clinicMember left join fetch clinicMember.clinic left join fetch clinicMember.userProfile where clinicMember.id =:id"
    )
    Optional<ClinicMember> findOneWithToOneRelationships(@Param("id") Long id);
}

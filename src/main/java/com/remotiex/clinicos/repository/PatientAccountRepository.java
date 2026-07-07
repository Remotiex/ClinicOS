package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.PatientAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PatientAccount entity.
 */
@Repository
public interface PatientAccountRepository extends JpaRepository<PatientAccount, Long>, JpaSpecificationExecutor<PatientAccount> {
    default Optional<PatientAccount> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<PatientAccount> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<PatientAccount> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select patientAccount from PatientAccount patientAccount left join fetch patientAccount.clinic",
        countQuery = "select count(patientAccount) from PatientAccount patientAccount"
    )
    Page<PatientAccount> findAllWithToOneRelationships(Pageable pageable);

    @Query("select patientAccount from PatientAccount patientAccount left join fetch patientAccount.clinic")
    List<PatientAccount> findAllWithToOneRelationships();

    @Query("select patientAccount from PatientAccount patientAccount left join fetch patientAccount.clinic where patientAccount.id =:id")
    Optional<PatientAccount> findOneWithToOneRelationships(@Param("id") Long id);
}

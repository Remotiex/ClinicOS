package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.ClinicMessage;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ClinicMessage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ClinicMessageRepository extends JpaRepository<ClinicMessage, Long>, JpaSpecificationExecutor<ClinicMessage> {}

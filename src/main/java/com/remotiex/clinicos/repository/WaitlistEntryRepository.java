package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.WaitlistEntry;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WaitlistEntry entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntry, Long> {}

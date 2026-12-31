package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.AppRelease;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AppRelease entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AppReleaseRepository extends JpaRepository<AppRelease, Long> {}

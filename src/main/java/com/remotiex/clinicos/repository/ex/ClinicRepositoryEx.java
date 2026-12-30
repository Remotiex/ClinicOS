package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Clinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) repository for {@link Clinic} lookups not provided by the generated repository.
 */
@Repository
public interface ClinicRepositoryEx extends JpaRepository<Clinic, Long> {
    boolean existsBySlug(String slug);
}

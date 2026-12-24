package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Clinic;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) repository for {@link Clinic} lookups not provided by the generated repository.
 */
@Repository
public interface ClinicRepositoryEx extends JpaRepository<Clinic, Long> {
    boolean existsBySlug(String slug);

    /** Cross-tenant search for the super-admin clinic list ONLY — never call it from a clinic-scoped path. */
    @Query(
        "select c from Clinic c where " +
            "lower(c.name) like lower(concat('%', :q, '%')) or " +
            "lower(c.slug) like lower(concat('%', :q, '%')) or " +
            "lower(c.specialty) like lower(concat('%', :q, '%')) or " +
            "lower(c.address) like lower(concat('%', :q, '%')) or " +
            "c.phone like concat('%', :q, '%') or " +
            "c.whatsappNumber like concat('%', :q, '%') " +
            "order by c.id desc"
    )
    List<Clinic> searchAll(@Param("q") String q);
}

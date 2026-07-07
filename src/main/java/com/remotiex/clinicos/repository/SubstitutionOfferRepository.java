package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.SubstitutionOffer;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SubstitutionOffer entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SubstitutionOfferRepository extends JpaRepository<SubstitutionOffer, Long> {}

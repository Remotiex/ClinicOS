package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.BookingLine;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the BookingLine entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BookingLineRepository extends JpaRepository<BookingLine, Long> {}

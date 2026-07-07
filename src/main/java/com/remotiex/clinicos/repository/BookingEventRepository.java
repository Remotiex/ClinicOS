package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.BookingEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the BookingEvent entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BookingEventRepository extends JpaRepository<BookingEvent, Long> {}

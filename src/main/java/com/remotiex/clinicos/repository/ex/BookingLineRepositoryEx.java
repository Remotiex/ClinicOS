package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.BookingLine;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** The billed lines of a visit (FR-44 mid-visit additions). Price is frozen when the line is added. */
@Repository
public interface BookingLineRepositoryEx extends JpaRepository<BookingLine, Long> {
    @EntityGraph(attributePaths = "serviceItem")
    List<BookingLine> findByBooking_IdOrderByIdAsc(Long bookingId);

    Optional<BookingLine> findOneByIdAndBooking_IdAndClinic_Id(Long id, Long bookingId, Long clinicId);

    Optional<BookingLine> findOneByClientId(UUID clientId);
}

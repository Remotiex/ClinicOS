package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.BookingLine;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** The billed lines of a visit (FR-44 mid-visit additions). Price is frozen when the line is added. */
@Repository
public interface BookingLineRepositoryEx extends JpaRepository<BookingLine, Long> {
    @EntityGraph(attributePaths = "serviceItem")
    List<BookingLine> findByBooking_IdOrderByIdAsc(Long bookingId);

    Optional<BookingLine> findOneByIdAndBooking_IdAndClinic_Id(Long id, Long bookingId, Long clinicId);

    Optional<BookingLine> findOneByClientId(UUID clientId);

    /** What each visit in a shift owes. A visit with nothing on its bill has no row. */
    @Query(
        "select l.booking.id as bookingId, sum(l.priceAtTime - coalesce(l.discount, 0)) as total from BookingLine l " +
            "where l.clinic.id = :clinicId and l.booking.shiftInstance.id = :shiftInstanceId group by l.booking.id"
    )
    List<BookingTotal> totalsDueInShift(@Param("clinicId") Long clinicId, @Param("shiftInstanceId") Long shiftInstanceId);

    interface BookingTotal {
        Long getBookingId();
        BigDecimal getTotal();
    }
}

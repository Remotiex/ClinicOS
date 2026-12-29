package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.WaitlistEntry;
import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import com.remotiex.clinicos.repository.ex.BookingRepositoryEx.ShiftBookingCount;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WaitlistRepositoryEx extends JpaRepository<WaitlistEntry, Long> {
    @EntityGraph(attributePaths = "profile.account")
    List<WaitlistEntry> findByShiftInstance_IdAndStatusOrderByPositionAsc(Long shiftInstanceId, WaitlistStatus status);

    Optional<WaitlistEntry> findFirstByShiftInstance_IdAndProfile_Id(Long shiftInstanceId, Long profileId);

    Optional<WaitlistEntry> findOneByIdAndShiftInstance_IdAndClinic_Id(Long id, Long shiftInstanceId, Long clinicId);

    @Query("select coalesce(max(w.position), 0) from WaitlistEntry w where w.shiftInstance.id = :shiftInstanceId")
    int lastPosition(@Param("shiftInstanceId") Long shiftInstanceId);

    @Query(
        "select w.shiftInstance.id as shiftInstanceId, count(w) as total from WaitlistEntry w " +
            "where w.shiftInstance.id in :shiftInstanceIds and w.status = :status group by w.shiftInstance.id"
    )
    List<ShiftBookingCount> countByShift(
        @Param("shiftInstanceIds") Collection<Long> shiftInstanceIds,
        @Param("status") WaitlistStatus status
    );
}

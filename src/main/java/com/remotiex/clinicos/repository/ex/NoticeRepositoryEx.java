package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Notice;
import com.remotiex.clinicos.domain.enumeration.NoticeAudience;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NoticeRepositoryEx extends JpaRepository<Notice, Long> {
    /** What a clinic is shown today, newest first. Leaves out notices from before the clinic joined. */
    @Query(
        "select n from Notice n where n.withdrawnAt is null and (n.lastDay is null or n.lastDay >= :today) " +
            "and n.audience in :audiences and n.publishedAt >= :joinedAt order by n.id desc"
    )
    List<Notice> findCurrent(
        @Param("today") LocalDate today,
        @Param("audiences") Collection<NoticeAudience> audiences,
        @Param("joinedAt") Instant joinedAt
    );

    List<Notice> findTop100ByOrderByIdDesc();
}

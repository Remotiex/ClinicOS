package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.NoticeRead;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NoticeReadRepositoryEx extends JpaRepository<NoticeRead, Long> {
    @Query("select r.notice.id from NoticeRead r where r.userProfile.id = :profileId")
    Set<Long> noticesReadBy(@Param("profileId") Long profileId);

    /** Keeps the first time. Two phones at once would break a check followed by an insert. */
    @Modifying
    @Query(
        value = "insert ignore into notice_read (notice_id, user_profile_id, read_at) values (:noticeId, :profileId, :readAt)",
        nativeQuery = true
    )
    void markRead(@Param("noticeId") Long noticeId, @Param("profileId") Long profileId, @Param("readAt") Instant readAt);

    @Query("select r.notice.id as noticeId, count(r) as readers from NoticeRead r group by r.notice.id")
    List<Readers> countReaders();

    interface Readers {
        Long getNoticeId();
        long getReaders();
    }
}

package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.NoticeRead;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the NoticeRead entity.
 */
@Repository
public interface NoticeReadRepository extends JpaRepository<NoticeRead, Long> {
    default Optional<NoticeRead> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<NoticeRead> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<NoticeRead> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select noticeRead from NoticeRead noticeRead left join fetch noticeRead.userProfile",
        countQuery = "select count(noticeRead) from NoticeRead noticeRead"
    )
    Page<NoticeRead> findAllWithToOneRelationships(Pageable pageable);

    @Query("select noticeRead from NoticeRead noticeRead left join fetch noticeRead.userProfile")
    List<NoticeRead> findAllWithToOneRelationships();

    @Query("select noticeRead from NoticeRead noticeRead left join fetch noticeRead.userProfile where noticeRead.id =:id")
    Optional<NoticeRead> findOneWithToOneRelationships(@Param("id") Long id);
}

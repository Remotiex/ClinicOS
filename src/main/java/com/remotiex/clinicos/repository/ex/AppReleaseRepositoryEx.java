package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.AppRelease;
import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppReleaseRepositoryEx extends JpaRepository<AppRelease, Long> {
    Optional<AppRelease> findOneByPlatform(AppPlatform platform);
}

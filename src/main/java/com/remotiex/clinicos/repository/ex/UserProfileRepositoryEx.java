package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.UserProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) repository for {@link UserProfile} lookups the generated repository doesn't
 * provide. Kept separate so JHipster regeneration never overwrites it.
 */
@Repository
public interface UserProfileRepositoryEx extends JpaRepository<UserProfile, Long> {
    boolean existsByPhone(String phone);

    Optional<UserProfile> findOneByPhone(String phone);

    Optional<UserProfile> findOneByInternalUserLogin(String login);
}

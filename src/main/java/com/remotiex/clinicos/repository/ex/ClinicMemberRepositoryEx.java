package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) repository for {@link ClinicMember} lookups used by the admin dashboard and
 * (later) tenant-role resolution.
 */
@Repository
public interface ClinicMemberRepositoryEx extends JpaRepository<ClinicMember, Long> {
    @EntityGraph(attributePaths = "userProfile")
    Optional<ClinicMember> findFirstByClinic_IdAndRole(Long clinicId, MemberRole role);

    @EntityGraph(attributePaths = "userProfile")
    List<ClinicMember> findByClinic_IdInAndRole(List<Long> clinicIds, MemberRole role);
}

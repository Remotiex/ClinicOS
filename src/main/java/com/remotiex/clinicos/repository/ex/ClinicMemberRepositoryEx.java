package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Custom ({@code Ex}) repository for {@link ClinicMember} lookups used by the admin dashboard,
 * tenant-role resolution, and clinic setup.
 */
@Repository
public interface ClinicMemberRepositoryEx extends JpaRepository<ClinicMember, Long> {
    /** The rule of {@code DoctorRulesEx.isDoctor}, for a member {@code m}. */
    String IS_DOCTOR =
        "(m.role = com.remotiex.clinicos.domain.enumeration.MemberRole.DOCTOR or " +
        "(m.role = com.remotiex.clinicos.domain.enumeration.MemberRole.OWNER and m.treatsPatients = true))";

    @Query("select m from ClinicMember m join fetch m.userProfile where m.clinic.id = :clinicId and " + IS_DOCTOR + " order by m.id")
    List<ClinicMember> findDoctors(@Param("clinicId") Long clinicId);

    @Query(
        "select count(m) from ClinicMember m where m.clinic.id = :clinicId and " +
            "m.status = com.remotiex.clinicos.domain.enumeration.MemberStatus.ACTIVE and " +
            IS_DOCTOR
    )
    long countActiveDoctors(@Param("clinicId") Long clinicId);

    @EntityGraph(attributePaths = "userProfile")
    Optional<ClinicMember> findFirstByClinic_IdAndRole(Long clinicId, MemberRole role);

    @EntityGraph(attributePaths = "userProfile")
    List<ClinicMember> findByClinic_IdInAndRole(List<Long> clinicIds, MemberRole role);

    /** Tenant-role resolution: the caller's membership in a given clinic. */
    @EntityGraph(attributePaths = "userProfile")
    Optional<ClinicMember> findOneByClinic_IdAndUserProfile_Id(Long clinicId, Long userProfileId);

    /** A single member scoped to a clinic (prevents cross-tenant access by id). */
    @EntityGraph(attributePaths = "userProfile")
    Optional<ClinicMember> findOneByIdAndClinic_Id(Long id, Long clinicId);

    /** All memberships of a user across clinics — powers GET /api/ex/me. */
    @EntityGraph(attributePaths = "clinic")
    List<ClinicMember> findByUserProfile_IdOrderByIdAsc(Long userProfileId);

    @EntityGraph(attributePaths = "userProfile")
    List<ClinicMember> findByClinic_IdAndRoleInOrderByIdAsc(Long clinicId, Collection<MemberRole> roles);

    boolean existsByIdAndClinic_IdAndRole(Long id, Long clinicId, MemberRole role);

    boolean existsByClinic_IdAndRoleIn(Long clinicId, Collection<MemberRole> roles);

    /** Resolve a batch of member ids to display names — tenant-constrained so a bare id can't cross clinics. */
    @EntityGraph(attributePaths = "userProfile")
    List<ClinicMember> findByIdInAndClinic_Id(Collection<Long> ids, Long clinicId);

    long countByClinic_IdAndRoleAndStatus(Long clinicId, MemberRole role, MemberStatus status);
}

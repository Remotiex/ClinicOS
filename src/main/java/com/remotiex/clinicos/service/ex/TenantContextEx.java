package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.UserProfileRepositoryEx;
import com.remotiex.clinicos.security.SecurityUtils;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Resolves the caller's tenant context and enforces per-clinic authorization.
 *
 * <p>This is the app-layer substitute for row-level security (MySQL has none): every clinic-scoped
 * endpoint calls one of the {@code require*} methods to confirm the JWT'd user is an ACTIVE member of
 * the target clinic with an allowed role, BEFORE any business logic. Failures map to 403.
 */
@Service
@Transactional(readOnly = true)
public class TenantContextEx {

    private final UserProfileRepositoryEx userProfileRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;

    public TenantContextEx(UserProfileRepositoryEx userProfileRepositoryEx, ClinicMemberRepositoryEx clinicMemberRepositoryEx) {
        this.userProfileRepositoryEx = userProfileRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
    }

    /** The domain profile of the currently authenticated user. */
    public UserProfile currentProfile() {
        String login = SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated"));
        return userProfileRepositoryEx
            .findOneByInternalUserLogin(login)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No profile for the current user"));
    }

    /** Require the caller to be an ACTIVE member of {@code clinicId} with one of {@code allowedRoles}. */
    public ClinicMember requireMember(Long clinicId, MemberRole... allowedRoles) {
        UserProfile profile = currentProfile();
        ClinicMember member = clinicMemberRepositoryEx
            .findOneByClinic_IdAndUserProfile_Id(clinicId, profile.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this clinic"));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Membership is not active");
        }
        if (allowedRoles.length > 0 && !Arrays.asList(allowedRoles).contains(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Insufficient role for this clinic");
        }
        return member;
    }

    /** Convenience: require the caller to be the clinic OWNER (setup/config actions). */
    public ClinicMember requireOwner(Long clinicId) {
        return requireMember(clinicId, MemberRole.OWNER);
    }
}

package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Authority;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.User;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.UserRepository;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.security.AuthoritiesConstants;
import com.remotiex.clinicos.service.ex.dto.StaffDtoEx;
import com.remotiex.clinicos.service.ex.dto.TemporaryPasswordEx;
import com.remotiex.clinicos.service.ex.mapper.SetupMapperEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.Objects;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tech.jhipster.security.RandomUtil;

/**
 * What the ClinicOS team may change in a clinic. Each action needs a reason and lands in the clinic's audit log.
 * Guarded by {@code SecurityConfigurationEx}, not by a clinic membership.
 */
@Service
@Transactional
public class AdminSupportServiceEx {

    private static final String ENTITY_NAME = "support";
    private static final String MEMBER = "ClinicMember";

    private final ClinicMemberRepositoryEx members;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CacheManager cacheManager;
    private final AuditLogRecorderEx audit;
    private final SubscriptionServiceEx subscriptions;
    private final CompensationServiceEx compensation;

    public AdminSupportServiceEx(
        ClinicMemberRepositoryEx members,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        CacheManager cacheManager,
        AuditLogRecorderEx audit,
        SubscriptionServiceEx subscriptions,
        CompensationServiceEx compensation
    ) {
        this.subscriptions = subscriptions;
        this.compensation = compensation;
        this.members = members;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cacheManager = cacheManager;
        this.audit = audit;
    }

    /** Clinic accounts sign in by phone and have no email, so they can't reset a password themselves. */
    public TemporaryPasswordEx resetPassword(Long clinicId, Long memberId, String reason) {
        ClinicMember member = member(clinicId, memberId);
        User user = member.getUserProfile().getInternalUser();
        if (user == null) {
            throw new BadRequestAlertException("This person has no account", ENTITY_NAME, "noaccount");
        }
        // Otherwise someone in operations could take over an admin who also belongs to a clinic.
        if (!user.getAuthorities().stream().map(Authority::getName).allMatch(AuthoritiesConstants.USER::equals)) {
            throw new BadRequestAlertException("This account belongs to the ClinicOS team", ENTITY_NAME, "teamaccount");
        }

        String temporaryPassword = RandomUtil.generatePassword();
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        userRepository.save(user);
        Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE)).evictIfPresent(user.getLogin());
        audit.record(member.getClinic(), null, MEMBER, memberId, "PASSWORD_RESET", null, "reason=" + reason.trim());
        return new TemporaryPasswordEx(member.getUserProfile().getPhone(), temporaryPassword);
    }

    public StaffDtoEx setStatus(Long clinicId, Long memberId, MemberStatus status, String reason) {
        ClinicMember member = member(clinicId, memberId);
        if (member.getRole() == MemberRole.OWNER) {
            throw new BadRequestAlertException("An owner can't be deactivated", ENTITY_NAME, "cannotchangeowner");
        }
        if (member.getStatus() != status) {
            if (status == MemberStatus.ACTIVE) {
                subscriptions.requireRoomFor(clinicId, member.getRole());
            }
            String before = "status=" + member.getStatus();
            compensation.onStatusChange(member, status);
            member.setStatus(status);
            members.save(member);
            String action = status == MemberStatus.ACTIVE ? "ACTIVATE" : "DEACTIVATE";
            audit.record(member.getClinic(), null, MEMBER, memberId, action, before, "status=" + status + "; reason=" + reason.trim());
        }
        return SetupMapperEx.from(member);
    }

    private ClinicMember member(Long clinicId, Long memberId) {
        return members
            .findOneByIdAndClinic_Id(memberId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found"));
    }
}

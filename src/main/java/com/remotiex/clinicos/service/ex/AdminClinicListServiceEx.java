package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx;
import com.remotiex.clinicos.repository.ex.AdminConsoleRepositoryEx.ClinicProgress;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicFilterEx;
import com.remotiex.clinicos.service.ex.dto.AdminClinicRowEx;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The ClinicOS team's clinics list, newest first. Cross-tenant on purpose: {@code SecurityConfigurationEx} guards it. */
@Service
@Transactional(readOnly = true)
public class AdminClinicListServiceEx {

    /** A clinic with no booking activity for this long needs a call. */
    static final int IDLE_DAYS = 7;

    private final AdminConsoleRepositoryEx console;
    private final ClinicMemberRepositoryEx members;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final ClinicClockEx clock;

    public AdminClinicListServiceEx(
        AdminConsoleRepositoryEx console,
        ClinicMemberRepositoryEx members,
        ClinicSubscriptionRepositoryEx subscriptions,
        ClinicClockEx clock
    ) {
        this.subscriptions = subscriptions;
        this.console = console;
        this.members = members;
        this.clock = clock;
    }

    public Page<AdminClinicRowEx> list(String query, AdminClinicFilterEx filter, Pageable page) {
        Page<Clinic> clinics = console.search(query == null ? "" : query.trim(), filter.name(), idleCutoff(), page);
        return new PageImpl<>(rows(clinics.getContent()), page, clinics.getTotalElements());
    }

    AdminClinicRowEx row(Clinic clinic) {
        return rows(List.of(clinic)).getFirst();
    }

    Instant idleCutoff() {
        return clock.startOfDay(clock.today().minusDays(IDLE_DAYS));
    }

    private List<AdminClinicRowEx> rows(List<Clinic> clinics) {
        if (clinics.isEmpty()) {
            return List.of();
        }
        List<Long> ids = clinics.stream().map(Clinic::getId).toList();
        Map<Long, ClinicProgress> progress = console
            .progressOf(ids)
            .stream()
            .collect(Collectors.toMap(ClinicProgress::getClinicId, Function.identity()));
        Map<Long, UserProfile> owners = members
            .findByClinic_IdInAndRole(ids, MemberRole.OWNER)
            .stream()
            .collect(Collectors.toMap(m -> m.getClinic().getId(), ClinicMember::getUserProfile, (a, b) -> a));
        Map<Long, ClinicSubscription> paying = subscriptions
            .findByClinic_IdIn(ids)
            .stream()
            .collect(Collectors.toMap(s -> s.getClinic().getId(), Function.identity()));
        return clinics
            .stream()
            .map(c -> toRow(c, progress.get(c.getId()), owners.get(c.getId()), paying.get(c.getId())))
            .toList();
    }

    private static AdminClinicRowEx toRow(Clinic clinic, ClinicProgress p, UserProfile owner, ClinicSubscription subscription) {
        return new AdminClinicRowEx(
            clinic.getId(),
            clinic.getName(),
            clinic.getSpecialty(),
            clinic.getCreatedAt(),
            p.getLastActivityAt(),
            owner != null ? owner.getFullName() : null,
            owner != null ? owner.getPhone() : null,
            new AdminClinicRowEx.Setup(p.getDoctor(), p.getServices(), p.getShifts(), p.getPay(), p.getPolicy()),
            subscription != null ? subscription.getStatus() : null,
            subscription != null ? subscription.getCoveredUntil() : null
        );
    }
}

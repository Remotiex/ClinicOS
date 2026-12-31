package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.Notice;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.NoticeAudience;
import com.remotiex.clinicos.domain.enumeration.PaymobPurpose;
import com.remotiex.clinicos.domain.enumeration.PaymobStatus;
import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.repository.ex.NoticeReadRepositoryEx;
import com.remotiex.clinicos.repository.ex.NoticeRepositoryEx;
import com.remotiex.clinicos.repository.ex.PaymobAttemptRepositoryEx;
import com.remotiex.clinicos.repository.ex.SubscriptionCardRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.NoticeDtoEx;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx.Billing;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx.BillingReason;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** What the app shows people in a clinic: notices from the ClinicOS team, and for owners what is due. */
@Service
@Transactional
public class NoticeServiceEx {

    private final TenantContextEx tenant;
    private final NoticeRepositoryEx notices;
    private final NoticeReadRepositoryEx reads;
    private final ClinicSubscriptionRepositoryEx subscriptions;
    private final SubscriptionCardRepositoryEx cards;
    private final PaymobAttemptRepositoryEx attempts;
    private final PaymobPropertiesEx paymob;
    private final ClinicClockEx clock;

    public NoticeServiceEx(
        TenantContextEx tenant,
        NoticeRepositoryEx notices,
        NoticeReadRepositoryEx reads,
        ClinicSubscriptionRepositoryEx subscriptions,
        SubscriptionCardRepositoryEx cards,
        PaymobAttemptRepositoryEx attempts,
        PaymobPropertiesEx paymob,
        ClinicClockEx clock
    ) {
        this.tenant = tenant;
        this.notices = notices;
        this.reads = reads;
        this.subscriptions = subscriptions;
        this.cards = cards;
        this.attempts = attempts;
        this.paymob = paymob;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public NoticesDtoEx list(Long clinicId) {
        ClinicMember member = tenant.requireMember(clinicId);
        Set<Long> read = reads.noticesReadBy(member.getUserProfile().getId());
        Billing billing =
            member.getRole() == MemberRole.OWNER ? subscriptions.findOneByClinic_Id(clinicId).map(this::billing).orElse(null) : null;
        return new NoticesDtoEx(
            billing,
            current(member)
                .stream()
                .map(n -> toDto(n, read.contains(n.getId())))
                .toList()
        );
    }

    public void markRead(Long clinicId, Long noticeId) {
        ClinicMember member = tenant.requireMember(clinicId);
        // Not found also for a notice meant for owners, or one no longer shown.
        if (
            current(member)
                .stream()
                .noneMatch(n -> n.getId().equals(noticeId))
        ) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notice not found");
        }
        reads.markRead(noticeId, member.getUserProfile().getId(), Instant.now());
    }

    private List<Notice> current(ClinicMember member) {
        Clinic clinic = member.getClinic();
        List<NoticeAudience> audiences =
            member.getRole() == MemberRole.OWNER ? List.of(NoticeAudience.values()) : List.of(NoticeAudience.EVERYONE);
        return notices.findCurrent(clock.today(), audiences, clinic.getCreatedAt());
    }

    private Billing billing(ClinicSubscription s) {
        LocalDate end = s.getCoveredUntil();
        boolean cancelled = Boolean.TRUE.equals(s.getCancelAtPeriodEnd());
        boolean soon = !clock.today().isBefore(end.minusDays(SubscriptionRulesEx.INVOICE_LEAD_DAYS));
        boolean chosen = s.getPlanVersion() != null;
        BillingReason reason = switch (s.getStatus()) {
            case PAST_DUE, READ_ONLY -> cancelled
                ? BillingReason.ENDED
                : !chosen
                    ? BillingReason.NO_PACKAGE
                    : cardDeclined(s)
                        ? BillingReason.CARD_DECLINED
                        : BillingReason.UNPAID;
            case TRIALING, ACTIVE, COMPED -> {
                if (!soon) {
                    yield null;
                }
                if (cancelled) {
                    yield BillingReason.ENDING;
                }
                if (!chosen) {
                    yield BillingReason.CHOOSE_PACKAGE;
                }
                if (paidByCard(s)) {
                    yield null;
                }
                yield switch (s.getStatus()) {
                    case TRIALING -> BillingReason.TRIAL_ENDING;
                    default -> BillingReason.PAYMENT_DUE;
                };
            }
        };
        if (reason == null && !cancelled && s.getNextVersion() != null) {
            return new Billing(BillingReason.PACKAGE_CHANGES, s.getNextPlanFrom());
        }
        return reason != null ? new Billing(reason, end) : null;
    }

    /** The job charges a saved card when the period starts, so its owner has nothing to do. */
    private boolean paidByCard(ClinicSubscription s) {
        return paymob.enabled() && !cards.findBySubscription_IdAndRemovedAtIsNullOrderByIsDefaultDescIdDesc(s.getId()).isEmpty();
    }

    private boolean cardDeclined(ClinicSubscription s) {
        return attempts
            .findFirstBySubscription_IdOrderByIdDesc(s.getId())
            .filter(a -> a.getPurpose() == PaymobPurpose.CARD_CHARGE && a.getStatus() == PaymobStatus.DECLINED)
            .isPresent();
    }

    private static NoticeDtoEx toDto(Notice n, boolean read) {
        return new NoticeDtoEx(
            n.getId(),
            n.getKind(),
            n.getTitleAr(),
            n.getTitleEn(),
            n.getBodyAr(),
            n.getBodyEn(),
            n.getPublishedAt(),
            read
        );
    }
}

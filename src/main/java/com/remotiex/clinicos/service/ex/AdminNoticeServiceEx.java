package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.config.Constants;
import com.remotiex.clinicos.domain.Notice;
import com.remotiex.clinicos.repository.ex.NoticeReadRepositoryEx;
import com.remotiex.clinicos.repository.ex.NoticeRepositoryEx;
import com.remotiex.clinicos.security.SecurityUtils;
import com.remotiex.clinicos.service.ex.dto.AdminNoticeDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.PublishNoticeVM;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The ClinicOS team's notices to every clinic. Guarded by {@code SecurityConfigurationEx}. */
@Service
@Transactional
public class AdminNoticeServiceEx {

    private static final String ENTITY_NAME = "Notice";

    private final NoticeRepositoryEx notices;
    private final NoticeReadRepositoryEx reads;
    private final AuditLogRecorderEx audit;
    private final ClinicClockEx clock;

    public AdminNoticeServiceEx(NoticeRepositoryEx notices, NoticeReadRepositoryEx reads, AuditLogRecorderEx audit, ClinicClockEx clock) {
        this.notices = notices;
        this.reads = reads;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<AdminNoticeDtoEx> list() {
        Map<Long, Long> readers = reads
            .countReaders()
            .stream()
            .collect(Collectors.toMap(NoticeReadRepositoryEx.Readers::getNoticeId, NoticeReadRepositoryEx.Readers::getReaders));
        return notices
            .findTop100ByOrderByIdDesc()
            .stream()
            .map(n -> toDto(n, readers.getOrDefault(n.getId(), 0L)))
            .toList();
    }

    public void publish(PublishNoticeVM vm) {
        if (vm.lastDay() != null && vm.lastDay().isBefore(clock.today())) {
            throw new BadRequestAlertException("The last day has already passed", ENTITY_NAME, "noticelastday");
        }
        Notice notice = notices.save(
            new Notice()
                .kind(vm.kind())
                .audience(vm.audience())
                .titleAr(vm.titleAr().trim())
                .titleEn(vm.titleEn().trim())
                .bodyAr(vm.bodyAr().trim())
                .bodyEn(vm.bodyEn().trim())
                .publishedAt(Instant.now())
                .publishedBy(SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM))
                .lastDay(vm.lastDay())
        );
        audit.record(null, null, ENTITY_NAME, notice.getId(), "PUBLISH", null, "title=" + notice.getTitleEn());
    }

    /** Nobody sees it any more. It stays in the team's list. */
    public void withdraw(Long noticeId) {
        Notice notice = notices.findById(noticeId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notice not found"));
        if (notice.getWithdrawnAt() == null) {
            notice.setWithdrawnAt(Instant.now());
            audit.record(null, null, ENTITY_NAME, noticeId, "WITHDRAW", null, "title=" + notice.getTitleEn());
        }
    }

    private AdminNoticeDtoEx toDto(Notice n, long readers) {
        AdminNoticeDtoEx.State state = AdminNoticeDtoEx.State.SHOWN;
        if (n.getWithdrawnAt() != null) {
            state = AdminNoticeDtoEx.State.WITHDRAWN;
        } else if (n.getLastDay() != null && n.getLastDay().isBefore(clock.today())) {
            state = AdminNoticeDtoEx.State.ENDED;
        }
        return new AdminNoticeDtoEx(
            n.getId(),
            n.getKind(),
            n.getAudience(),
            n.getTitleAr(),
            n.getTitleEn(),
            n.getBodyAr(),
            n.getBodyEn(),
            n.getPublishedAt(),
            n.getPublishedBy(),
            n.getLastDay(),
            state,
            readers
        );
    }
}

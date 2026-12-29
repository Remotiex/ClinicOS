package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AdminNoticeServiceEx;
import com.remotiex.clinicos.service.ex.dto.AdminNoticeDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.PublishNoticeVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** The team's notices to clinics. {@code SecurityConfigurationEx} lets admins and operations in. */
@RestController
@RequestMapping("/api/admin/ex/notices")
public class AdminNoticeResourceEx {

    private final AdminNoticeServiceEx notices;

    public AdminNoticeResourceEx(AdminNoticeServiceEx notices) {
        this.notices = notices;
    }

    @GetMapping
    public List<AdminNoticeDtoEx> list() {
        return notices.list();
    }

    @PostMapping
    public List<AdminNoticeDtoEx> publish(@Valid @RequestBody PublishNoticeVM vm) {
        notices.publish(vm);
        return notices.list();
    }

    @PostMapping("/{noticeId}/withdraw")
    public List<AdminNoticeDtoEx> withdraw(@PathVariable Long noticeId) {
        notices.withdraw(noticeId);
        return notices.list();
    }
}

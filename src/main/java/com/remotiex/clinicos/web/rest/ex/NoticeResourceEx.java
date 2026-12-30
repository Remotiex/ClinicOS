package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.NoticeServiceEx;
import com.remotiex.clinicos.service.ex.dto.NoticesDtoEx;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Notices in the app, for every member of the clinic. Authorization enforced in the service. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/notices")
public class NoticeResourceEx {

    private final NoticeServiceEx notices;

    public NoticeResourceEx(NoticeServiceEx notices) {
        this.notices = notices;
    }

    @GetMapping
    public NoticesDtoEx list(@PathVariable Long clinicId) {
        return notices.list(clinicId);
    }

    @PutMapping("/{noticeId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable Long clinicId, @PathVariable Long noticeId) {
        notices.markRead(clinicId, noticeId);
    }
}

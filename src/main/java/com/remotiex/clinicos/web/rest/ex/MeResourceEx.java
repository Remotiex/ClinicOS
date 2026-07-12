package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.MeServiceEx;
import com.remotiex.clinicos.service.ex.dto.MeDtoEx;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The authenticated caller's identity + clinic memberships. Requires a valid JWT. */
@RestController
@RequestMapping("/api/ex")
public class MeResourceEx {

    private final MeServiceEx meService;

    public MeResourceEx(MeServiceEx meService) {
        this.meService = meService;
    }

    @GetMapping("/me")
    public MeDtoEx me() {
        return meService.me();
    }
}

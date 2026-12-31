package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.AppVersionServiceEx;
import com.remotiex.clinicos.service.ex.dto.AppVersionDtoEx;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** PUBLIC: an old app must be able to ask before anyone signs in. The app sends both headers with every request. */
@RestController
@RequestMapping("/api/ex/public/app-version")
public class AppVersionResourceEx {

    private final AppVersionServiceEx service;

    public AppVersionResourceEx(AppVersionServiceEx service) {
        this.service = service;
    }

    @GetMapping
    public AppVersionDtoEx check(
        @RequestHeader(name = "X-App-Platform", required = false) String platform,
        @RequestHeader(name = "X-App-Version", required = false) String version
    ) {
        return service.check(platform, version);
    }
}

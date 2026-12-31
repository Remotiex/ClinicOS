package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.AppRelease;
import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import com.remotiex.clinicos.repository.ex.AppReleaseRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.AppVersionDtoEx;
import com.remotiex.clinicos.service.ex.dto.AppVersionDtoEx.Status;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tells an app whether it is too old. It never blocks one that it can't recognise. */
@Service
@Transactional(readOnly = true)
public class AppVersionServiceEx {

    private final AppReleaseRepositoryEx releases;

    public AppVersionServiceEx(AppReleaseRepositoryEx releases) {
        this.releases = releases;
    }

    public AppVersionDtoEx check(String platform, String version) {
        AppRelease release = platform(platform);
        if (release == null) {
            return new AppVersionDtoEx(Status.CURRENT, null);
        }
        Status status = isOlder(version, release.getOldestVersion())
            ? Status.UPDATE_REQUIRED
            : isOlder(version, release.getNewestVersion())
                ? Status.UPDATE_AVAILABLE
                : Status.CURRENT;
        return new AppVersionDtoEx(status, release.getNewestVersion());
    }

    private AppRelease platform(String name) {
        for (AppPlatform platform : AppPlatform.values()) {
            if (platform.name().equalsIgnoreCase(name)) {
                return releases.findOneByPlatform(platform).orElse(null);
            }
        }
        return null;
    }

    private static boolean isOlder(String version, String limit) {
        return AppVersionEx.parse(version)
            .flatMap(v -> AppVersionEx.parse(limit).map(l -> v.compareTo(l) < 0))
            .orElse(false);
    }
}

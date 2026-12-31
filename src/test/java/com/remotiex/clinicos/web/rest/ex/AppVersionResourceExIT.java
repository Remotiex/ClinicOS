package com.remotiex.clinicos.web.rest.ex;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.AppRelease;
import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import com.remotiex.clinicos.repository.ex.AppReleaseRepositoryEx;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** An old app is told to update, without signing in. */
@AutoConfigureMockMvc
@IntegrationTest
@Transactional
class AppVersionResourceExIT {

    private static final String PATH = "/api/ex/public/app-version";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppReleaseRepositoryEx releases;

    @BeforeEach
    void oldestIs130AndNewestIs1100() {
        releases.deleteAllInBatch();
        releases.saveAndFlush(new AppRelease().platform(AppPlatform.ANDROID).oldestVersion("1.3.0").newestVersion("1.10.0"));
    }

    /** Compared by number: 1.9.0 is older than 1.10.0. What can't be recognised is never blocked. */
    @ParameterizedTest
    @CsvSource({
        "android,1.2.9,UPDATE_REQUIRED",
        "android,1.3.0,UPDATE_AVAILABLE",
        "android,1.9.0,UPDATE_AVAILABLE",
        "ANDROID,1.10.0,CURRENT",
        "android,2.0.0,CURRENT",
        "android,not-a-version,CURRENT",
        "ios,1.0.0,CURRENT",
        "fridge,1.0.0,CURRENT",
    })
    void comparesTheAppWithItsPlatformsLimits(String platform, String version, String expected) throws Exception {
        mockMvc
            .perform(get(PATH).header("X-App-Platform", platform).header("X-App-Version", version))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(expected));
    }

    @Test
    void anAppThatSendsNothingIsNotBlocked() throws Exception {
        mockMvc.perform(get(PATH)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CURRENT"));
    }
}

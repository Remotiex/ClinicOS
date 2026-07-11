package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicOnboardingServiceEx;
import com.remotiex.clinicos.service.ex.dto.ClinicSignupResultEx;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicSignupVM;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public self-serve clinic owner signup. Whitelisted in {@code SecurityConfiguration}
 * ({@code POST /api/ex/onboarding} is permitAll).
 */
@RestController
@RequestMapping("/api/ex")
public class ClinicOnboardingResourceEx {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicOnboardingResourceEx.class);

    private final ClinicOnboardingServiceEx onboardingService;

    public ClinicOnboardingResourceEx(ClinicOnboardingServiceEx onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping("/onboarding")
    public ResponseEntity<ClinicSignupResultEx> signup(@Valid @RequestBody ClinicSignupVM vm) throws URISyntaxException {
        LOG.debug("REST request to onboard clinic '{}'", vm.getClinicName());
        ClinicSignupResultEx result = onboardingService.signup(vm);
        return ResponseEntity.created(new URI("/api/ex/clinics/" + result.clinicId())).body(result);
    }
}

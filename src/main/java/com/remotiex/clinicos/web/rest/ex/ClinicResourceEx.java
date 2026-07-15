package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicCopyServiceEx;
import com.remotiex.clinicos.service.ex.ClinicOnboardingServiceEx;
import com.remotiex.clinicos.service.ex.dto.ClinicCreatedDtoEx;
import com.remotiex.clinicos.service.ex.dto.CopyClinicResultEx;
import com.remotiex.clinicos.web.rest.ex.vm.AddClinicVM;
import com.remotiex.clinicos.web.rest.ex.vm.CopyClinicVM;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clinic creation for an already-authenticated owner (add another clinic / branch). Requires a valid
 * JWT (falls under the {@code /api/**} authenticated rule); the new clinic is owned by the caller.
 * Contrast with {@code POST /api/ex/onboarding}, which is the public new-account signup.
 */
@RestController
@RequestMapping("/api/ex/clinics")
public class ClinicResourceEx {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicResourceEx.class);

    private final ClinicOnboardingServiceEx onboardingService;
    private final ClinicCopyServiceEx clinicCopyService;

    public ClinicResourceEx(ClinicOnboardingServiceEx onboardingService, ClinicCopyServiceEx clinicCopyService) {
        this.onboardingService = onboardingService;
        this.clinicCopyService = clinicCopyService;
    }

    @PostMapping
    public ResponseEntity<ClinicCreatedDtoEx> addClinic(@Valid @RequestBody AddClinicVM vm) throws URISyntaxException {
        LOG.debug("REST request to add clinic '{}' for current owner", vm.getName());
        ClinicCreatedDtoEx result = onboardingService.addClinicForCurrentUser(vm);
        return ResponseEntity.created(new URI("/api/ex/clinics/" + result.clinicId())).body(result);
    }

    /**
     * Seed {@code targetClinicId} from {@code sourceClinicId} (branch onboarding). Caller must OWN
     * both clinics — see {@link ClinicCopyServiceEx}.
     */
    @PostMapping("/{targetClinicId}/copy-from/{sourceClinicId}")
    public CopyClinicResultEx copyFrom(
        @PathVariable Long targetClinicId,
        @PathVariable Long sourceClinicId,
        @RequestBody(required = false) CopyClinicVM vm
    ) {
        LOG.debug("REST request to copy clinic {} into {}", sourceClinicId, targetClinicId);
        return clinicCopyService.copy(targetClinicId, sourceClinicId, vm != null ? vm : new CopyClinicVM());
    }
}

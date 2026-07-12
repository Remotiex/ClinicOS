package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ClinicSettingsServiceEx;
import com.remotiex.clinicos.service.ex.dto.ClinicPolicyDtoEx;
import com.remotiex.clinicos.service.ex.dto.ClinicSettingsDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicPolicyVM;
import com.remotiex.clinicos.web.rest.ex.vm.ClinicSettingsVM;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Clinic settings + booking policy (owner-configured). Authorization is enforced in the service. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}")
public class ClinicSettingsResourceEx {

    private final ClinicSettingsServiceEx settingsService;

    public ClinicSettingsResourceEx(ClinicSettingsServiceEx settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/settings")
    public ClinicSettingsDtoEx getSettings(@PathVariable Long clinicId) {
        return settingsService.getSettings(clinicId);
    }

    @PutMapping("/settings")
    public ClinicSettingsDtoEx updateSettings(@PathVariable Long clinicId, @Valid @RequestBody ClinicSettingsVM vm) {
        return settingsService.updateSettings(clinicId, vm);
    }

    @GetMapping("/policy")
    public ClinicPolicyDtoEx getActivePolicy(@PathVariable Long clinicId) {
        return settingsService
            .getActivePolicy(clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No active policy"));
    }

    @PutMapping("/policy")
    public ResponseEntity<ClinicPolicyDtoEx> publishPolicy(@PathVariable Long clinicId, @Valid @RequestBody ClinicPolicyVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settingsService.publishPolicy(clinicId, vm));
    }
}

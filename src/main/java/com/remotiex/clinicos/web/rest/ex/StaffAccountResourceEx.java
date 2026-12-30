package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.security.SecurityUtils;
import com.remotiex.clinicos.service.ex.StaffAccountServiceEx;
import com.remotiex.clinicos.service.ex.dto.StaffAccountCreatedDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ChooseStaffPasswordVM;
import com.remotiex.clinicos.web.rest.ex.vm.CreateStaffAccountVM;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Accounts of the ClinicOS team. {@code SecurityConfigurationEx} decides who may call each path. */
@RestController
public class StaffAccountResourceEx {

    private final StaffAccountServiceEx staffAccounts;

    public StaffAccountResourceEx(StaffAccountServiceEx staffAccounts) {
        this.staffAccounts = staffAccounts;
    }

    /** Admins only. */
    @PostMapping("/api/admin/ex/staff-accounts")
    public ResponseEntity<StaffAccountCreatedDtoEx> create(@Valid @RequestBody CreateStaffAccountVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffAccounts.create(vm));
    }

    /** Only an account that still has its temporary password. Sign in again afterwards to get the real role. */
    @PostMapping("/api/ex/staff-account/password")
    public ResponseEntity<Void> chooseFirstPassword(@Valid @RequestBody ChooseStaffPasswordVM vm) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Not signed in"));
        staffAccounts.chooseFirstPassword(login, vm.newPassword());
        return ResponseEntity.noContent().build();
    }
}

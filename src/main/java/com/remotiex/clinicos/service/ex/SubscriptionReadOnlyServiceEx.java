package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.repository.ex.ClinicSubscriptionRepositoryEx;
import com.remotiex.clinicos.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Whether a clinic can only be read, because its ClinicOS subscription ran out unpaid. */
@Service
@Transactional(readOnly = true)
public class SubscriptionReadOnlyServiceEx {

    private final ClinicSubscriptionRepositoryEx subscriptions;

    public SubscriptionReadOnlyServiceEx(ClinicSubscriptionRepositoryEx subscriptions) {
        this.subscriptions = subscriptions;
    }

    /** False for anyone who isn't an active member: the endpoint answers 403, without saying whether the clinic has paid. */
    public boolean appliesToCaller(Long clinicId) {
        return SecurityUtils.getCurrentUserLogin()
            .filter(login -> subscriptions.isReadOnlyForMember(clinicId, login))
            .isPresent();
    }
}

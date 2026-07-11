package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.ClinicMemberRepositoryEx;
import com.remotiex.clinicos.repository.ex.ClinicRepositoryEx;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.service.ex.dto.AdminClinicRowEx;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read side of the super-admin "onboarded clinics" dashboard.
 *
 * <p>Cross-tenant by design (this is platform admin, gated by {@code ROLE_ADMIN} at the URL layer),
 * so it deliberately does NOT apply a clinic filter. A free-text {@code query} is served from
 * Elasticsearch; otherwise the full list comes from the database, newest first. Owner identity is
 * batch-loaded to avoid N+1.
 */
@Service
@Transactional(readOnly = true)
public class AdminClinicQueryServiceEx {

    private static final Logger LOG = LoggerFactory.getLogger(AdminClinicQueryServiceEx.class);

    private final ClinicRepositoryEx clinicRepositoryEx;
    private final ClinicMemberRepositoryEx clinicMemberRepositoryEx;
    private final ClinicSearchRepository clinicSearchRepository;

    public AdminClinicQueryServiceEx(
        ClinicRepositoryEx clinicRepositoryEx,
        ClinicMemberRepositoryEx clinicMemberRepositoryEx,
        ClinicSearchRepository clinicSearchRepository
    ) {
        this.clinicRepositoryEx = clinicRepositoryEx;
        this.clinicMemberRepositoryEx = clinicMemberRepositoryEx;
        this.clinicSearchRepository = clinicSearchRepository;
    }

    public List<AdminClinicRowEx> listClinics(String query) {
        List<Clinic> clinics;
        if (query != null && !query.isBlank()) {
            LOG.debug("Admin clinic search via Elasticsearch: '{}'", query);
            clinics = clinicSearchRepository.search(query).collect(Collectors.toList());
        } else {
            clinics = clinicRepositoryEx.findAll(Sort.by(Sort.Direction.DESC, "id"));
        }
        if (clinics.isEmpty()) {
            return List.of();
        }

        List<Long> clinicIds = clinics.stream().map(Clinic::getId).toList();
        Map<Long, ClinicMember> ownersByClinicId = clinicMemberRepositoryEx
            .findByClinic_IdInAndRole(clinicIds, MemberRole.OWNER)
            .stream()
            .collect(Collectors.toMap(m -> m.getClinic().getId(), Function.identity(), (a, b) -> a));

        return clinics.stream().map(clinic -> toRow(clinic, ownersByClinicId.get(clinic.getId()))).toList();
    }

    private AdminClinicRowEx toRow(Clinic clinic, ClinicMember owner) {
        UserProfile ownerProfile = owner != null ? owner.getUserProfile() : null;
        return new AdminClinicRowEx(
            clinic.getId(),
            clinic.getName(),
            clinic.getSlug(),
            clinic.getSpecialty(),
            clinic.getAddress(),
            clinic.getConfirmationMode(),
            clinic.getQueuePolicy(),
            ownerProfile != null ? ownerProfile.getFullName() : null,
            ownerProfile != null ? ownerProfile.getPhone() : null
        );
    }
}

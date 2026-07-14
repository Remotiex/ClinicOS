package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.repository.PatientProfileRepository;
import com.remotiex.clinicos.repository.search.PatientProfileSearchRepository;
import com.remotiex.clinicos.service.criteria.PatientProfileCriteria;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import com.remotiex.clinicos.service.mapper.PatientProfileMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link PatientProfile} entities in the database.
 * The main input is a {@link PatientProfileCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PatientProfileDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PatientProfileQueryService extends QueryService<PatientProfile> {

    private static final Logger LOG = LoggerFactory.getLogger(PatientProfileQueryService.class);

    private final PatientProfileRepository patientProfileRepository;

    private final PatientProfileMapper patientProfileMapper;

    private final PatientProfileSearchRepository patientProfileSearchRepository;

    public PatientProfileQueryService(
        PatientProfileRepository patientProfileRepository,
        PatientProfileMapper patientProfileMapper,
        PatientProfileSearchRepository patientProfileSearchRepository
    ) {
        this.patientProfileRepository = patientProfileRepository;
        this.patientProfileMapper = patientProfileMapper;
        this.patientProfileSearchRepository = patientProfileSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link PatientProfileDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PatientProfileDTO> findByCriteria(PatientProfileCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<PatientProfile> specification = createSpecification(criteria);
        return patientProfileRepository.findAll(specification, page).map(patientProfileMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PatientProfileCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<PatientProfile> specification = createSpecification(criteria);
        return patientProfileRepository.count(specification);
    }

    /**
     * Function to convert {@link PatientProfileCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<PatientProfile> createSpecification(PatientProfileCriteria criteria) {
        Specification<PatientProfile> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(PatientProfile_.clinic, JoinType.LEFT);
                root.fetch(PatientProfile_.account, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), PatientProfile_.id),
                    buildStringSpecification(criteria.getFullName(), PatientProfile_.fullName),
                    buildRangeSpecification(criteria.getBirthYear(), PatientProfile_.birthYear),
                    buildStringSpecification(criteria.getGender(), PatientProfile_.gender),
                    buildSpecification(criteria.getClientId(), PatientProfile_.clientId),
                    buildStringSpecification(criteria.getFileNumber(), PatientProfile_.fileNumber),
                    buildSpecification(criteria.getClinicId(), root -> root.join(PatientProfile_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getAccountId(), root ->
                        root.join(PatientProfile_.account, JoinType.LEFT).get(PatientAccount_.id)
                    )
                )
            );
        }
        return specification;
    }
}

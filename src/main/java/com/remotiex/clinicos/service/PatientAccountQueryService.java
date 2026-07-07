package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.repository.PatientAccountRepository;
import com.remotiex.clinicos.repository.search.PatientAccountSearchRepository;
import com.remotiex.clinicos.service.criteria.PatientAccountCriteria;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import com.remotiex.clinicos.service.mapper.PatientAccountMapper;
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
 * Service for executing complex queries for {@link PatientAccount} entities in the database.
 * The main input is a {@link PatientAccountCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PatientAccountDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PatientAccountQueryService extends QueryService<PatientAccount> {

    private static final Logger LOG = LoggerFactory.getLogger(PatientAccountQueryService.class);

    private final PatientAccountRepository patientAccountRepository;

    private final PatientAccountMapper patientAccountMapper;

    private final PatientAccountSearchRepository patientAccountSearchRepository;

    public PatientAccountQueryService(
        PatientAccountRepository patientAccountRepository,
        PatientAccountMapper patientAccountMapper,
        PatientAccountSearchRepository patientAccountSearchRepository
    ) {
        this.patientAccountRepository = patientAccountRepository;
        this.patientAccountMapper = patientAccountMapper;
        this.patientAccountSearchRepository = patientAccountSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link PatientAccountDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PatientAccountDTO> findByCriteria(PatientAccountCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<PatientAccount> specification = createSpecification(criteria);
        return patientAccountRepository.findAll(specification, page).map(patientAccountMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PatientAccountCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<PatientAccount> specification = createSpecification(criteria);
        return patientAccountRepository.count(specification);
    }

    /**
     * Function to convert {@link PatientAccountCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<PatientAccount> createSpecification(PatientAccountCriteria criteria) {
        Specification<PatientAccount> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(PatientAccount_.clinic, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), PatientAccount_.id),
                    buildStringSpecification(criteria.getPhone(), PatientAccount_.phone),
                    buildSpecification(criteria.getIsBlocked(), PatientAccount_.isBlocked),
                    buildStringSpecification(criteria.getBlockReason(), PatientAccount_.blockReason),
                    buildSpecification(criteria.getClinicId(), root -> root.join(PatientAccount_.clinic, JoinType.LEFT).get(Clinic_.id))
                )
            );
        }
        return specification;
    }
}

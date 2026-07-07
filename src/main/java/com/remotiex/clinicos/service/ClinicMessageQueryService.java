package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.repository.ClinicMessageRepository;
import com.remotiex.clinicos.repository.search.ClinicMessageSearchRepository;
import com.remotiex.clinicos.service.criteria.ClinicMessageCriteria;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
import com.remotiex.clinicos.service.mapper.ClinicMessageMapper;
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
 * Service for executing complex queries for {@link ClinicMessage} entities in the database.
 * The main input is a {@link ClinicMessageCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ClinicMessageDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ClinicMessageQueryService extends QueryService<ClinicMessage> {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicMessageQueryService.class);

    private final ClinicMessageRepository clinicMessageRepository;

    private final ClinicMessageMapper clinicMessageMapper;

    private final ClinicMessageSearchRepository clinicMessageSearchRepository;

    public ClinicMessageQueryService(
        ClinicMessageRepository clinicMessageRepository,
        ClinicMessageMapper clinicMessageMapper,
        ClinicMessageSearchRepository clinicMessageSearchRepository
    ) {
        this.clinicMessageRepository = clinicMessageRepository;
        this.clinicMessageMapper = clinicMessageMapper;
        this.clinicMessageSearchRepository = clinicMessageSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link ClinicMessageDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ClinicMessageDTO> findByCriteria(ClinicMessageCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ClinicMessage> specification = createSpecification(criteria);
        return clinicMessageRepository.findAll(specification, page).map(clinicMessageMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ClinicMessageCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<ClinicMessage> specification = createSpecification(criteria);
        return clinicMessageRepository.count(specification);
    }

    /**
     * Function to convert {@link ClinicMessageCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ClinicMessage> createSpecification(ClinicMessageCriteria criteria) {
        Specification<ClinicMessage> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(ClinicMessage_.clinic, JoinType.LEFT);
                root.fetch(ClinicMessage_.booking, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), ClinicMessage_.id),
                    buildSpecification(criteria.getChannel(), ClinicMessage_.channel),
                    buildStringSpecification(criteria.getPurpose(), ClinicMessage_.purpose),
                    buildStringSpecification(criteria.getToPhone(), ClinicMessage_.toPhone),
                    buildStringSpecification(criteria.getTemplateKey(), ClinicMessage_.templateKey),
                    buildSpecification(criteria.getStatus(), ClinicMessage_.status),
                    buildRangeSpecification(criteria.getCost(), ClinicMessage_.cost),
                    buildSpecification(criteria.getClinicId(), root -> root.join(ClinicMessage_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getBookingId(), root -> root.join(ClinicMessage_.booking, JoinType.LEFT).get(Booking_.id))
                )
            );
        }
        return specification;
    }
}

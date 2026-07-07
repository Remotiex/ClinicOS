package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.repository.LedgerTransactionRepository;
import com.remotiex.clinicos.repository.search.LedgerTransactionSearchRepository;
import com.remotiex.clinicos.service.criteria.LedgerTransactionCriteria;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.mapper.LedgerTransactionMapper;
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
 * Service for executing complex queries for {@link LedgerTransaction} entities in the database.
 * The main input is a {@link LedgerTransactionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link LedgerTransactionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class LedgerTransactionQueryService extends QueryService<LedgerTransaction> {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerTransactionQueryService.class);

    private final LedgerTransactionRepository ledgerTransactionRepository;

    private final LedgerTransactionMapper ledgerTransactionMapper;

    private final LedgerTransactionSearchRepository ledgerTransactionSearchRepository;

    public LedgerTransactionQueryService(
        LedgerTransactionRepository ledgerTransactionRepository,
        LedgerTransactionMapper ledgerTransactionMapper,
        LedgerTransactionSearchRepository ledgerTransactionSearchRepository
    ) {
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.ledgerTransactionMapper = ledgerTransactionMapper;
        this.ledgerTransactionSearchRepository = ledgerTransactionSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link LedgerTransactionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<LedgerTransactionDTO> findByCriteria(LedgerTransactionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<LedgerTransaction> specification = createSpecification(criteria);
        return ledgerTransactionRepository.findAll(specification, page).map(ledgerTransactionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(LedgerTransactionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<LedgerTransaction> specification = createSpecification(criteria);
        return ledgerTransactionRepository.count(specification);
    }

    /**
     * Function to convert {@link LedgerTransactionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<LedgerTransaction> createSpecification(LedgerTransactionCriteria criteria) {
        Specification<LedgerTransaction> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(LedgerTransaction_.clinic, JoinType.LEFT);
                root.fetch(LedgerTransaction_.booking, JoinType.LEFT);
                root.fetch(LedgerTransaction_.shiftInstance, JoinType.LEFT);
                root.fetch(LedgerTransaction_.reversesTransaction, JoinType.LEFT);
                root.fetch(LedgerTransaction_.createdBy, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), LedgerTransaction_.id),
                    buildSpecification(criteria.getKind(), LedgerTransaction_.kind),
                    buildStringSpecification(criteria.getOverrideReason(), LedgerTransaction_.overrideReason),
                    buildRangeSpecification(criteria.getAt(), LedgerTransaction_.at),
                    buildSpecification(criteria.getClientId(), LedgerTransaction_.clientId),
                    buildSpecification(criteria.getClinicId(), root -> root.join(LedgerTransaction_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getBookingId(), root ->
                        root.join(LedgerTransaction_.booking, JoinType.LEFT).get(Booking_.id)
                    ),
                    buildSpecification(criteria.getShiftInstanceId(), root ->
                        root.join(LedgerTransaction_.shiftInstance, JoinType.LEFT).get(ShiftInstance_.id)
                    ),
                    buildSpecification(criteria.getReversesTransactionId(), root ->
                        root.join(LedgerTransaction_.reversesTransaction, JoinType.LEFT).get(LedgerTransaction_.id)
                    ),
                    buildSpecification(criteria.getCreatedById(), root ->
                        root.join(LedgerTransaction_.createdBy, JoinType.LEFT).get(UserProfile_.id)
                    )
                )
            );
        }
        return specification;
    }
}

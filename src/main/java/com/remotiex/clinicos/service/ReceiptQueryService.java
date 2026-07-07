package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.repository.ReceiptRepository;
import com.remotiex.clinicos.repository.search.ReceiptSearchRepository;
import com.remotiex.clinicos.service.criteria.ReceiptCriteria;
import com.remotiex.clinicos.service.dto.ReceiptDTO;
import com.remotiex.clinicos.service.mapper.ReceiptMapper;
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
 * Service for executing complex queries for {@link Receipt} entities in the database.
 * The main input is a {@link ReceiptCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ReceiptDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ReceiptQueryService extends QueryService<Receipt> {

    private static final Logger LOG = LoggerFactory.getLogger(ReceiptQueryService.class);

    private final ReceiptRepository receiptRepository;

    private final ReceiptMapper receiptMapper;

    private final ReceiptSearchRepository receiptSearchRepository;

    public ReceiptQueryService(
        ReceiptRepository receiptRepository,
        ReceiptMapper receiptMapper,
        ReceiptSearchRepository receiptSearchRepository
    ) {
        this.receiptRepository = receiptRepository;
        this.receiptMapper = receiptMapper;
        this.receiptSearchRepository = receiptSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link ReceiptDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ReceiptDTO> findByCriteria(ReceiptCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Receipt> specification = createSpecification(criteria);
        return receiptRepository.findAll(specification, page).map(receiptMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ReceiptCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Receipt> specification = createSpecification(criteria);
        return receiptRepository.count(specification);
    }

    /**
     * Function to convert {@link ReceiptCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Receipt> createSpecification(ReceiptCriteria criteria) {
        Specification<Receipt> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Receipt_.clinic, JoinType.LEFT);
                root.fetch(Receipt_.payment, JoinType.LEFT);
                root.fetch(Receipt_.supersedesReceipt, JoinType.LEFT);
                root.fetch(Receipt_.message, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Receipt_.id),
                    buildRangeSpecification(criteria.getReceiptNo(), Receipt_.receiptNo),
                    buildRangeSpecification(criteria.getVersion(), Receipt_.version),
                    buildRangeSpecification(criteria.getAmount(), Receipt_.amount),
                    buildStringSpecification(criteria.getPublicToken(), Receipt_.publicToken),
                    buildSpecification(criteria.getDelivery(), Receipt_.delivery),
                    buildRangeSpecification(criteria.getDeliveredAt(), Receipt_.deliveredAt),
                    buildSpecification(criteria.getClinicId(), root -> root.join(Receipt_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getPaymentId(), root -> root.join(Receipt_.payment, JoinType.LEFT).get(Payment_.id)),
                    buildSpecification(criteria.getSupersedesReceiptId(), root ->
                        root.join(Receipt_.supersedesReceipt, JoinType.LEFT).get(Receipt_.id)
                    ),
                    buildSpecification(criteria.getMessageId(), root -> root.join(Receipt_.message, JoinType.LEFT).get(ClinicMessage_.id))
                )
            );
        }
        return specification;
    }
}

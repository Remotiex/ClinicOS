package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.repository.BookingRepository;
import com.remotiex.clinicos.repository.search.BookingSearchRepository;
import com.remotiex.clinicos.service.criteria.BookingCriteria;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.mapper.BookingMapper;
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
 * Service for executing complex queries for {@link Booking} entities in the database.
 * The main input is a {@link BookingCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link BookingDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class BookingQueryService extends QueryService<Booking> {

    private static final Logger LOG = LoggerFactory.getLogger(BookingQueryService.class);

    private final BookingRepository bookingRepository;

    private final BookingMapper bookingMapper;

    private final BookingSearchRepository bookingSearchRepository;

    public BookingQueryService(
        BookingRepository bookingRepository,
        BookingMapper bookingMapper,
        BookingSearchRepository bookingSearchRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.bookingMapper = bookingMapper;
        this.bookingSearchRepository = bookingSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link BookingDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingDTO> findByCriteria(BookingCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Booking> specification = createSpecification(criteria);
        return bookingRepository.findAll(specification, page).map(bookingMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(BookingCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Booking> specification = createSpecification(criteria);
        return bookingRepository.count(specification);
    }

    /**
     * Function to convert {@link BookingCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Booking> createSpecification(BookingCriteria criteria) {
        Specification<Booking> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(Booking_.clinic, JoinType.LEFT);
                root.fetch(Booking_.shiftInstance, JoinType.LEFT);
                root.fetch(Booking_.profile, JoinType.LEFT);
                root.fetch(Booking_.account, JoinType.LEFT);
                root.fetch(Booking_.visitTypeService, JoinType.LEFT);
                root.fetch(Booking_.parentBooking, JoinType.LEFT);
                root.fetch(Booking_.policyVersion, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Booking_.id),
                    buildSpecification(criteria.getState(), Booking_.state),
                    buildRangeSpecification(criteria.getQueueNumber(), Booking_.queueNumber),
                    buildRangeSpecification(criteria.getQueuePosition(), Booking_.queuePosition),
                    buildSpecification(criteria.getSource(), Booking_.source),
                    buildSpecification(criteria.getIsOverbook(), Booking_.isOverbook),
                    buildSpecification(criteria.getIsSkipped(), Booking_.isSkipped),
                    buildStringSpecification(criteria.getCancellationReason(), Booking_.cancellationReason),
                    buildRangeSpecification(criteria.getExpiresAt(), Booking_.expiresAt),
                    buildSpecification(criteria.getClientId(), Booking_.clientId),
                    buildSpecification(criteria.getClinicId(), root -> root.join(Booking_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getShiftInstanceId(), root ->
                        root.join(Booking_.shiftInstance, JoinType.LEFT).get(ShiftInstance_.id)
                    ),
                    buildSpecification(criteria.getProfileId(), root -> root.join(Booking_.profile, JoinType.LEFT).get(PatientProfile_.id)),
                    buildSpecification(criteria.getAccountId(), root -> root.join(Booking_.account, JoinType.LEFT).get(PatientAccount_.id)),
                    buildSpecification(criteria.getVisitTypeServiceId(), root ->
                        root.join(Booking_.visitTypeService, JoinType.LEFT).get(ServiceItem_.id)
                    ),
                    buildSpecification(criteria.getParentBookingId(), root ->
                        root.join(Booking_.parentBooking, JoinType.LEFT).get(Booking_.id)
                    ),
                    buildSpecification(criteria.getPolicyVersionId(), root ->
                        root.join(Booking_.policyVersion, JoinType.LEFT).get(ClinicPolicy_.id)
                    )
                )
            );
        }
        return specification;
    }
}

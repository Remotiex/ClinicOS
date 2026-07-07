package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.*; // for static metamodels
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.repository.ShiftInstanceRepository;
import com.remotiex.clinicos.repository.search.ShiftInstanceSearchRepository;
import com.remotiex.clinicos.service.criteria.ShiftInstanceCriteria;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.mapper.ShiftInstanceMapper;
import jakarta.persistence.criteria.JoinType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link ShiftInstance} entities in the database.
 * The main input is a {@link ShiftInstanceCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ShiftInstanceDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ShiftInstanceQueryService extends QueryService<ShiftInstance> {

    private static final Logger LOG = LoggerFactory.getLogger(ShiftInstanceQueryService.class);

    private final ShiftInstanceRepository shiftInstanceRepository;

    private final ShiftInstanceMapper shiftInstanceMapper;

    private final ShiftInstanceSearchRepository shiftInstanceSearchRepository;

    public ShiftInstanceQueryService(
        ShiftInstanceRepository shiftInstanceRepository,
        ShiftInstanceMapper shiftInstanceMapper,
        ShiftInstanceSearchRepository shiftInstanceSearchRepository
    ) {
        this.shiftInstanceRepository = shiftInstanceRepository;
        this.shiftInstanceMapper = shiftInstanceMapper;
        this.shiftInstanceSearchRepository = shiftInstanceSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ShiftInstanceDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ShiftInstanceDTO> findByCriteria(ShiftInstanceCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<ShiftInstance> specification = createSpecification(criteria);
        return shiftInstanceMapper.toDto(shiftInstanceRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ShiftInstanceCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<ShiftInstance> specification = createSpecification(criteria);
        return shiftInstanceRepository.count(specification);
    }

    /**
     * Function to convert {@link ShiftInstanceCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ShiftInstance> createSpecification(ShiftInstanceCriteria criteria) {
        Specification<ShiftInstance> specification = Specification.unrestricted();
        specification = specification.and((root, query, builder) -> {
            if (Long.class != query.getResultType()) {
                root.fetch(ShiftInstance_.clinic, JoinType.LEFT);
                root.fetch(ShiftInstance_.template, JoinType.LEFT);
                root.fetch(ShiftInstance_.doctorMember, JoinType.LEFT);
                root.fetch(ShiftInstance_.substituteMember, JoinType.LEFT);
            }
            return null;
        });
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), ShiftInstance_.id),
                    buildRangeSpecification(criteria.getDate(), ShiftInstance_.date),
                    buildStringSpecification(criteria.getStartTime(), ShiftInstance_.startTime),
                    buildStringSpecification(criteria.getEndTime(), ShiftInstance_.endTime),
                    buildRangeSpecification(criteria.getCapacity(), ShiftInstance_.capacity),
                    buildSpecification(criteria.getStatus(), ShiftInstance_.status),
                    buildRangeSpecification(criteria.getNextQueueNumber(), ShiftInstance_.nextQueueNumber),
                    buildSpecification(criteria.getClinicId(), root -> root.join(ShiftInstance_.clinic, JoinType.LEFT).get(Clinic_.id)),
                    buildSpecification(criteria.getTemplateId(), root ->
                        root.join(ShiftInstance_.template, JoinType.LEFT).get(ShiftTemplate_.id)
                    ),
                    buildSpecification(criteria.getDoctorMemberId(), root ->
                        root.join(ShiftInstance_.doctorMember, JoinType.LEFT).get(ClinicMember_.id)
                    ),
                    buildSpecification(criteria.getSubstituteMemberId(), root ->
                        root.join(ShiftInstance_.substituteMember, JoinType.LEFT).get(ClinicMember_.id)
                    )
                )
            );
        }
        return specification;
    }
}

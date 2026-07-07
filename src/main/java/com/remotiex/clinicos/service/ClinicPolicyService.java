package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.repository.ClinicPolicyRepository;
import com.remotiex.clinicos.repository.search.ClinicPolicySearchRepository;
import com.remotiex.clinicos.service.dto.ClinicPolicyDTO;
import com.remotiex.clinicos.service.mapper.ClinicPolicyMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ClinicPolicy}.
 */
@Service
@Transactional
public class ClinicPolicyService {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicPolicyService.class);

    private final ClinicPolicyRepository clinicPolicyRepository;

    private final ClinicPolicyMapper clinicPolicyMapper;

    private final ClinicPolicySearchRepository clinicPolicySearchRepository;

    public ClinicPolicyService(
        ClinicPolicyRepository clinicPolicyRepository,
        ClinicPolicyMapper clinicPolicyMapper,
        ClinicPolicySearchRepository clinicPolicySearchRepository
    ) {
        this.clinicPolicyRepository = clinicPolicyRepository;
        this.clinicPolicyMapper = clinicPolicyMapper;
        this.clinicPolicySearchRepository = clinicPolicySearchRepository;
    }

    /**
     * Save a clinicPolicy.
     *
     * @param clinicPolicyDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicPolicyDTO save(ClinicPolicyDTO clinicPolicyDTO) {
        LOG.debug("Request to save ClinicPolicy : {}", clinicPolicyDTO);
        ClinicPolicy clinicPolicy = clinicPolicyMapper.toEntity(clinicPolicyDTO);
        clinicPolicy = clinicPolicyRepository.save(clinicPolicy);
        clinicPolicySearchRepository.index(clinicPolicy);
        return clinicPolicyMapper.toDto(clinicPolicy);
    }

    /**
     * Update a clinicPolicy.
     *
     * @param clinicPolicyDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicPolicyDTO update(ClinicPolicyDTO clinicPolicyDTO) {
        LOG.debug("Request to update ClinicPolicy : {}", clinicPolicyDTO);
        ClinicPolicy clinicPolicy = clinicPolicyMapper.toEntity(clinicPolicyDTO);
        clinicPolicy = clinicPolicyRepository.save(clinicPolicy);
        clinicPolicySearchRepository.index(clinicPolicy);
        return clinicPolicyMapper.toDto(clinicPolicy);
    }

    /**
     * Partially update a clinicPolicy.
     *
     * @param clinicPolicyDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ClinicPolicyDTO> partialUpdate(ClinicPolicyDTO clinicPolicyDTO) {
        LOG.debug("Request to partially update ClinicPolicy : {}", clinicPolicyDTO);

        return clinicPolicyRepository
            .findById(clinicPolicyDTO.getId())
            .map(existingClinicPolicy -> {
                clinicPolicyMapper.partialUpdate(existingClinicPolicy, clinicPolicyDTO);

                return existingClinicPolicy;
            })
            .map(clinicPolicyRepository::save)
            .map(savedClinicPolicy -> {
                clinicPolicySearchRepository.index(savedClinicPolicy);
                return savedClinicPolicy;
            })
            .map(clinicPolicyMapper::toDto);
    }

    /**
     * Get all the clinicPolicies.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicPolicyDTO> findAll() {
        LOG.debug("Request to get all ClinicPolicies");
        return clinicPolicyRepository.findAll().stream().map(clinicPolicyMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the clinicPolicies with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ClinicPolicyDTO> findAllWithEagerRelationships(Pageable pageable) {
        return clinicPolicyRepository.findAllWithEagerRelationships(pageable).map(clinicPolicyMapper::toDto);
    }

    /**
     * Get one clinicPolicy by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ClinicPolicyDTO> findOne(Long id) {
        LOG.debug("Request to get ClinicPolicy : {}", id);
        return clinicPolicyRepository.findOneWithEagerRelationships(id).map(clinicPolicyMapper::toDto);
    }

    /**
     * Delete the clinicPolicy by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ClinicPolicy : {}", id);
        clinicPolicyRepository.deleteById(id);
        clinicPolicySearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the clinicPolicy corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicPolicyDTO> search(String query) {
        LOG.debug("Request to search ClinicPolicies for query {}", query);
        try {
            return StreamSupport.stream(clinicPolicySearchRepository.search(query).spliterator(), false)
                .map(clinicPolicyMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

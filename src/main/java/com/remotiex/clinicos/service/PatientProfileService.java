package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.repository.PatientProfileRepository;
import com.remotiex.clinicos.repository.search.PatientProfileSearchRepository;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import com.remotiex.clinicos.service.mapper.PatientProfileMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.PatientProfile}.
 */
@Service
@Transactional
public class PatientProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(PatientProfileService.class);

    private final PatientProfileRepository patientProfileRepository;

    private final PatientProfileMapper patientProfileMapper;

    private final PatientProfileSearchRepository patientProfileSearchRepository;

    public PatientProfileService(
        PatientProfileRepository patientProfileRepository,
        PatientProfileMapper patientProfileMapper,
        PatientProfileSearchRepository patientProfileSearchRepository
    ) {
        this.patientProfileRepository = patientProfileRepository;
        this.patientProfileMapper = patientProfileMapper;
        this.patientProfileSearchRepository = patientProfileSearchRepository;
    }

    /**
     * Save a patientProfile.
     *
     * @param patientProfileDTO the entity to save.
     * @return the persisted entity.
     */
    public PatientProfileDTO save(PatientProfileDTO patientProfileDTO) {
        LOG.debug("Request to save PatientProfile : {}", patientProfileDTO);
        PatientProfile patientProfile = patientProfileMapper.toEntity(patientProfileDTO);
        patientProfile = patientProfileRepository.save(patientProfile);
        patientProfileSearchRepository.index(patientProfile);
        return patientProfileMapper.toDto(patientProfile);
    }

    /**
     * Update a patientProfile.
     *
     * @param patientProfileDTO the entity to save.
     * @return the persisted entity.
     */
    public PatientProfileDTO update(PatientProfileDTO patientProfileDTO) {
        LOG.debug("Request to update PatientProfile : {}", patientProfileDTO);
        PatientProfile patientProfile = patientProfileMapper.toEntity(patientProfileDTO);
        patientProfile = patientProfileRepository.save(patientProfile);
        patientProfileSearchRepository.index(patientProfile);
        return patientProfileMapper.toDto(patientProfile);
    }

    /**
     * Partially update a patientProfile.
     *
     * @param patientProfileDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PatientProfileDTO> partialUpdate(PatientProfileDTO patientProfileDTO) {
        LOG.debug("Request to partially update PatientProfile : {}", patientProfileDTO);

        return patientProfileRepository
            .findById(patientProfileDTO.getId())
            .map(existingPatientProfile -> {
                patientProfileMapper.partialUpdate(existingPatientProfile, patientProfileDTO);

                return existingPatientProfile;
            })
            .map(patientProfileRepository::save)
            .map(savedPatientProfile -> {
                patientProfileSearchRepository.index(savedPatientProfile);
                return savedPatientProfile;
            })
            .map(patientProfileMapper::toDto);
    }

    /**
     * Get all the patientProfiles with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PatientProfileDTO> findAllWithEagerRelationships(Pageable pageable) {
        return patientProfileRepository.findAllWithEagerRelationships(pageable).map(patientProfileMapper::toDto);
    }

    /**
     * Get one patientProfile by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PatientProfileDTO> findOne(Long id) {
        LOG.debug("Request to get PatientProfile : {}", id);
        return patientProfileRepository.findOneWithEagerRelationships(id).map(patientProfileMapper::toDto);
    }

    /**
     * Delete the patientProfile by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PatientProfile : {}", id);
        patientProfileRepository.deleteById(id);
        patientProfileSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the patientProfile corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PatientProfileDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of PatientProfiles for query {}", query);
        return patientProfileSearchRepository.search(query, pageable).map(patientProfileMapper::toDto);
    }
}

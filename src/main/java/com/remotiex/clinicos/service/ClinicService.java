package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.repository.ClinicRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.mapper.ClinicMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.Clinic}.
 */
@Service
@Transactional
public class ClinicService {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicService.class);

    private final ClinicRepository clinicRepository;

    private final ClinicMapper clinicMapper;

    private final ClinicSearchRepository clinicSearchRepository;

    public ClinicService(ClinicRepository clinicRepository, ClinicMapper clinicMapper, ClinicSearchRepository clinicSearchRepository) {
        this.clinicRepository = clinicRepository;
        this.clinicMapper = clinicMapper;
        this.clinicSearchRepository = clinicSearchRepository;
    }

    /**
     * Save a clinic.
     *
     * @param clinicDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicDTO save(ClinicDTO clinicDTO) {
        LOG.debug("Request to save Clinic : {}", clinicDTO);
        Clinic clinic = clinicMapper.toEntity(clinicDTO);
        clinic = clinicRepository.save(clinic);
        clinicSearchRepository.index(clinic);
        return clinicMapper.toDto(clinic);
    }

    /**
     * Update a clinic.
     *
     * @param clinicDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicDTO update(ClinicDTO clinicDTO) {
        LOG.debug("Request to update Clinic : {}", clinicDTO);
        Clinic clinic = clinicMapper.toEntity(clinicDTO);
        clinic = clinicRepository.save(clinic);
        clinicSearchRepository.index(clinic);
        return clinicMapper.toDto(clinic);
    }

    /**
     * Partially update a clinic.
     *
     * @param clinicDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ClinicDTO> partialUpdate(ClinicDTO clinicDTO) {
        LOG.debug("Request to partially update Clinic : {}", clinicDTO);

        return clinicRepository
            .findById(clinicDTO.getId())
            .map(existingClinic -> {
                clinicMapper.partialUpdate(existingClinic, clinicDTO);

                return existingClinic;
            })
            .map(clinicRepository::save)
            .map(savedClinic -> {
                clinicSearchRepository.index(savedClinic);
                return savedClinic;
            })
            .map(clinicMapper::toDto);
    }

    /**
     * Get all the clinics.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicDTO> findAll() {
        LOG.debug("Request to get all Clinics");
        return clinicRepository.findAll().stream().map(clinicMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one clinic by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ClinicDTO> findOne(Long id) {
        LOG.debug("Request to get Clinic : {}", id);
        return clinicRepository.findById(id).map(clinicMapper::toDto);
    }

    /**
     * Delete the clinic by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Clinic : {}", id);
        clinicRepository.deleteById(id);
        clinicSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the clinic corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicDTO> search(String query) {
        LOG.debug("Request to search Clinics for query {}", query);
        try {
            return StreamSupport.stream(clinicSearchRepository.search(query).spliterator(), false).map(clinicMapper::toDto).toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

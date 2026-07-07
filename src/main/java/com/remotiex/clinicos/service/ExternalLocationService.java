package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ExternalLocation;
import com.remotiex.clinicos.repository.ExternalLocationRepository;
import com.remotiex.clinicos.repository.search.ExternalLocationSearchRepository;
import com.remotiex.clinicos.service.dto.ExternalLocationDTO;
import com.remotiex.clinicos.service.mapper.ExternalLocationMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ExternalLocation}.
 */
@Service
@Transactional
public class ExternalLocationService {

    private static final Logger LOG = LoggerFactory.getLogger(ExternalLocationService.class);

    private final ExternalLocationRepository externalLocationRepository;

    private final ExternalLocationMapper externalLocationMapper;

    private final ExternalLocationSearchRepository externalLocationSearchRepository;

    public ExternalLocationService(
        ExternalLocationRepository externalLocationRepository,
        ExternalLocationMapper externalLocationMapper,
        ExternalLocationSearchRepository externalLocationSearchRepository
    ) {
        this.externalLocationRepository = externalLocationRepository;
        this.externalLocationMapper = externalLocationMapper;
        this.externalLocationSearchRepository = externalLocationSearchRepository;
    }

    /**
     * Save a externalLocation.
     *
     * @param externalLocationDTO the entity to save.
     * @return the persisted entity.
     */
    public ExternalLocationDTO save(ExternalLocationDTO externalLocationDTO) {
        LOG.debug("Request to save ExternalLocation : {}", externalLocationDTO);
        ExternalLocation externalLocation = externalLocationMapper.toEntity(externalLocationDTO);
        externalLocation = externalLocationRepository.save(externalLocation);
        externalLocationSearchRepository.index(externalLocation);
        return externalLocationMapper.toDto(externalLocation);
    }

    /**
     * Update a externalLocation.
     *
     * @param externalLocationDTO the entity to save.
     * @return the persisted entity.
     */
    public ExternalLocationDTO update(ExternalLocationDTO externalLocationDTO) {
        LOG.debug("Request to update ExternalLocation : {}", externalLocationDTO);
        ExternalLocation externalLocation = externalLocationMapper.toEntity(externalLocationDTO);
        externalLocation = externalLocationRepository.save(externalLocation);
        externalLocationSearchRepository.index(externalLocation);
        return externalLocationMapper.toDto(externalLocation);
    }

    /**
     * Partially update a externalLocation.
     *
     * @param externalLocationDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ExternalLocationDTO> partialUpdate(ExternalLocationDTO externalLocationDTO) {
        LOG.debug("Request to partially update ExternalLocation : {}", externalLocationDTO);

        return externalLocationRepository
            .findById(externalLocationDTO.getId())
            .map(existingExternalLocation -> {
                externalLocationMapper.partialUpdate(existingExternalLocation, externalLocationDTO);

                return existingExternalLocation;
            })
            .map(externalLocationRepository::save)
            .map(savedExternalLocation -> {
                externalLocationSearchRepository.index(savedExternalLocation);
                return savedExternalLocation;
            })
            .map(externalLocationMapper::toDto);
    }

    /**
     * Get all the externalLocations.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ExternalLocationDTO> findAll() {
        LOG.debug("Request to get all ExternalLocations");
        return externalLocationRepository
            .findAll()
            .stream()
            .map(externalLocationMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the externalLocations with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ExternalLocationDTO> findAllWithEagerRelationships(Pageable pageable) {
        return externalLocationRepository.findAllWithEagerRelationships(pageable).map(externalLocationMapper::toDto);
    }

    /**
     * Get one externalLocation by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ExternalLocationDTO> findOne(Long id) {
        LOG.debug("Request to get ExternalLocation : {}", id);
        return externalLocationRepository.findOneWithEagerRelationships(id).map(externalLocationMapper::toDto);
    }

    /**
     * Delete the externalLocation by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ExternalLocation : {}", id);
        externalLocationRepository.deleteById(id);
        externalLocationSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the externalLocation corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ExternalLocationDTO> search(String query) {
        LOG.debug("Request to search ExternalLocations for query {}", query);
        try {
            return StreamSupport.stream(externalLocationSearchRepository.search(query).spliterator(), false)
                .map(externalLocationMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

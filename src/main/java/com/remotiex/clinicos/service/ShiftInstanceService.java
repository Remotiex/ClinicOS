package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.repository.ShiftInstanceRepository;
import com.remotiex.clinicos.repository.search.ShiftInstanceSearchRepository;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.mapper.ShiftInstanceMapper;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ShiftInstance}.
 */
@Service
@Transactional
public class ShiftInstanceService {

    private static final Logger LOG = LoggerFactory.getLogger(ShiftInstanceService.class);

    private final ShiftInstanceRepository shiftInstanceRepository;

    private final ShiftInstanceMapper shiftInstanceMapper;

    private final ShiftInstanceSearchRepository shiftInstanceSearchRepository;

    public ShiftInstanceService(
        ShiftInstanceRepository shiftInstanceRepository,
        ShiftInstanceMapper shiftInstanceMapper,
        ShiftInstanceSearchRepository shiftInstanceSearchRepository
    ) {
        this.shiftInstanceRepository = shiftInstanceRepository;
        this.shiftInstanceMapper = shiftInstanceMapper;
        this.shiftInstanceSearchRepository = shiftInstanceSearchRepository;
    }

    /**
     * Save a shiftInstance.
     *
     * @param shiftInstanceDTO the entity to save.
     * @return the persisted entity.
     */
    public ShiftInstanceDTO save(ShiftInstanceDTO shiftInstanceDTO) {
        LOG.debug("Request to save ShiftInstance : {}", shiftInstanceDTO);
        ShiftInstance shiftInstance = shiftInstanceMapper.toEntity(shiftInstanceDTO);
        shiftInstance = shiftInstanceRepository.save(shiftInstance);
        shiftInstanceSearchRepository.index(shiftInstance);
        return shiftInstanceMapper.toDto(shiftInstance);
    }

    /**
     * Update a shiftInstance.
     *
     * @param shiftInstanceDTO the entity to save.
     * @return the persisted entity.
     */
    public ShiftInstanceDTO update(ShiftInstanceDTO shiftInstanceDTO) {
        LOG.debug("Request to update ShiftInstance : {}", shiftInstanceDTO);
        ShiftInstance shiftInstance = shiftInstanceMapper.toEntity(shiftInstanceDTO);
        shiftInstance = shiftInstanceRepository.save(shiftInstance);
        shiftInstanceSearchRepository.index(shiftInstance);
        return shiftInstanceMapper.toDto(shiftInstance);
    }

    /**
     * Partially update a shiftInstance.
     *
     * @param shiftInstanceDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ShiftInstanceDTO> partialUpdate(ShiftInstanceDTO shiftInstanceDTO) {
        LOG.debug("Request to partially update ShiftInstance : {}", shiftInstanceDTO);

        return shiftInstanceRepository
            .findById(shiftInstanceDTO.getId())
            .map(existingShiftInstance -> {
                shiftInstanceMapper.partialUpdate(existingShiftInstance, shiftInstanceDTO);

                return existingShiftInstance;
            })
            .map(shiftInstanceRepository::save)
            .map(savedShiftInstance -> {
                shiftInstanceSearchRepository.index(savedShiftInstance);
                return savedShiftInstance;
            })
            .map(shiftInstanceMapper::toDto);
    }

    /**
     * Get all the shiftInstances with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ShiftInstanceDTO> findAllWithEagerRelationships(Pageable pageable) {
        return shiftInstanceRepository.findAllWithEagerRelationships(pageable).map(shiftInstanceMapper::toDto);
    }

    /**
     * Get one shiftInstance by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ShiftInstanceDTO> findOne(Long id) {
        LOG.debug("Request to get ShiftInstance : {}", id);
        return shiftInstanceRepository.findOneWithEagerRelationships(id).map(shiftInstanceMapper::toDto);
    }

    /**
     * Delete the shiftInstance by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ShiftInstance : {}", id);
        shiftInstanceRepository.deleteById(id);
        shiftInstanceSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the shiftInstance corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ShiftInstanceDTO> search(String query) {
        LOG.debug("Request to search ShiftInstances for query {}", query);
        try {
            return StreamSupport.stream(shiftInstanceSearchRepository.search(query).spliterator(), false)
                .map(shiftInstanceMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

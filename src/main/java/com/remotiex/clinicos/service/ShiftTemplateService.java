package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.repository.ShiftTemplateRepository;
import com.remotiex.clinicos.repository.search.ShiftTemplateSearchRepository;
import com.remotiex.clinicos.service.dto.ShiftTemplateDTO;
import com.remotiex.clinicos.service.mapper.ShiftTemplateMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ShiftTemplate}.
 */
@Service
@Transactional
public class ShiftTemplateService {

    private static final Logger LOG = LoggerFactory.getLogger(ShiftTemplateService.class);

    private final ShiftTemplateRepository shiftTemplateRepository;

    private final ShiftTemplateMapper shiftTemplateMapper;

    private final ShiftTemplateSearchRepository shiftTemplateSearchRepository;

    public ShiftTemplateService(
        ShiftTemplateRepository shiftTemplateRepository,
        ShiftTemplateMapper shiftTemplateMapper,
        ShiftTemplateSearchRepository shiftTemplateSearchRepository
    ) {
        this.shiftTemplateRepository = shiftTemplateRepository;
        this.shiftTemplateMapper = shiftTemplateMapper;
        this.shiftTemplateSearchRepository = shiftTemplateSearchRepository;
    }

    /**
     * Save a shiftTemplate.
     *
     * @param shiftTemplateDTO the entity to save.
     * @return the persisted entity.
     */
    public ShiftTemplateDTO save(ShiftTemplateDTO shiftTemplateDTO) {
        LOG.debug("Request to save ShiftTemplate : {}", shiftTemplateDTO);
        ShiftTemplate shiftTemplate = shiftTemplateMapper.toEntity(shiftTemplateDTO);
        shiftTemplate = shiftTemplateRepository.save(shiftTemplate);
        shiftTemplateSearchRepository.index(shiftTemplate);
        return shiftTemplateMapper.toDto(shiftTemplate);
    }

    /**
     * Update a shiftTemplate.
     *
     * @param shiftTemplateDTO the entity to save.
     * @return the persisted entity.
     */
    public ShiftTemplateDTO update(ShiftTemplateDTO shiftTemplateDTO) {
        LOG.debug("Request to update ShiftTemplate : {}", shiftTemplateDTO);
        ShiftTemplate shiftTemplate = shiftTemplateMapper.toEntity(shiftTemplateDTO);
        shiftTemplate = shiftTemplateRepository.save(shiftTemplate);
        shiftTemplateSearchRepository.index(shiftTemplate);
        return shiftTemplateMapper.toDto(shiftTemplate);
    }

    /**
     * Partially update a shiftTemplate.
     *
     * @param shiftTemplateDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ShiftTemplateDTO> partialUpdate(ShiftTemplateDTO shiftTemplateDTO) {
        LOG.debug("Request to partially update ShiftTemplate : {}", shiftTemplateDTO);

        return shiftTemplateRepository
            .findById(shiftTemplateDTO.getId())
            .map(existingShiftTemplate -> {
                shiftTemplateMapper.partialUpdate(existingShiftTemplate, shiftTemplateDTO);

                return existingShiftTemplate;
            })
            .map(shiftTemplateRepository::save)
            .map(savedShiftTemplate -> {
                shiftTemplateSearchRepository.index(savedShiftTemplate);
                return savedShiftTemplate;
            })
            .map(shiftTemplateMapper::toDto);
    }

    /**
     * Get all the shiftTemplates.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ShiftTemplateDTO> findAll() {
        LOG.debug("Request to get all ShiftTemplates");
        return shiftTemplateRepository.findAll().stream().map(shiftTemplateMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the shiftTemplates with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ShiftTemplateDTO> findAllWithEagerRelationships(Pageable pageable) {
        return shiftTemplateRepository.findAllWithEagerRelationships(pageable).map(shiftTemplateMapper::toDto);
    }

    /**
     * Get one shiftTemplate by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ShiftTemplateDTO> findOne(Long id) {
        LOG.debug("Request to get ShiftTemplate : {}", id);
        return shiftTemplateRepository.findOneWithEagerRelationships(id).map(shiftTemplateMapper::toDto);
    }

    /**
     * Delete the shiftTemplate by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ShiftTemplate : {}", id);
        shiftTemplateRepository.deleteById(id);
        shiftTemplateSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the shiftTemplate corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ShiftTemplateDTO> search(String query) {
        LOG.debug("Request to search ShiftTemplates for query {}", query);
        try {
            return StreamSupport.stream(shiftTemplateSearchRepository.search(query).spliterator(), false)
                .map(shiftTemplateMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

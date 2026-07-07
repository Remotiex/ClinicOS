package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.repository.DayCloseRepository;
import com.remotiex.clinicos.repository.search.DayCloseSearchRepository;
import com.remotiex.clinicos.service.dto.DayCloseDTO;
import com.remotiex.clinicos.service.mapper.DayCloseMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.DayClose}.
 */
@Service
@Transactional
public class DayCloseService {

    private static final Logger LOG = LoggerFactory.getLogger(DayCloseService.class);

    private final DayCloseRepository dayCloseRepository;

    private final DayCloseMapper dayCloseMapper;

    private final DayCloseSearchRepository dayCloseSearchRepository;

    public DayCloseService(
        DayCloseRepository dayCloseRepository,
        DayCloseMapper dayCloseMapper,
        DayCloseSearchRepository dayCloseSearchRepository
    ) {
        this.dayCloseRepository = dayCloseRepository;
        this.dayCloseMapper = dayCloseMapper;
        this.dayCloseSearchRepository = dayCloseSearchRepository;
    }

    /**
     * Save a dayClose.
     *
     * @param dayCloseDTO the entity to save.
     * @return the persisted entity.
     */
    public DayCloseDTO save(DayCloseDTO dayCloseDTO) {
        LOG.debug("Request to save DayClose : {}", dayCloseDTO);
        DayClose dayClose = dayCloseMapper.toEntity(dayCloseDTO);
        dayClose = dayCloseRepository.save(dayClose);
        dayCloseSearchRepository.index(dayClose);
        return dayCloseMapper.toDto(dayClose);
    }

    /**
     * Update a dayClose.
     *
     * @param dayCloseDTO the entity to save.
     * @return the persisted entity.
     */
    public DayCloseDTO update(DayCloseDTO dayCloseDTO) {
        LOG.debug("Request to update DayClose : {}", dayCloseDTO);
        DayClose dayClose = dayCloseMapper.toEntity(dayCloseDTO);
        dayClose = dayCloseRepository.save(dayClose);
        dayCloseSearchRepository.index(dayClose);
        return dayCloseMapper.toDto(dayClose);
    }

    /**
     * Partially update a dayClose.
     *
     * @param dayCloseDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DayCloseDTO> partialUpdate(DayCloseDTO dayCloseDTO) {
        LOG.debug("Request to partially update DayClose : {}", dayCloseDTO);

        return dayCloseRepository
            .findById(dayCloseDTO.getId())
            .map(existingDayClose -> {
                dayCloseMapper.partialUpdate(existingDayClose, dayCloseDTO);

                return existingDayClose;
            })
            .map(dayCloseRepository::save)
            .map(savedDayClose -> {
                dayCloseSearchRepository.index(savedDayClose);
                return savedDayClose;
            })
            .map(dayCloseMapper::toDto);
    }

    /**
     * Get all the dayCloses.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<DayCloseDTO> findAll() {
        LOG.debug("Request to get all DayCloses");
        return dayCloseRepository.findAll().stream().map(dayCloseMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the dayCloses with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DayCloseDTO> findAllWithEagerRelationships(Pageable pageable) {
        return dayCloseRepository.findAllWithEagerRelationships(pageable).map(dayCloseMapper::toDto);
    }

    /**
     * Get one dayClose by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DayCloseDTO> findOne(Long id) {
        LOG.debug("Request to get DayClose : {}", id);
        return dayCloseRepository.findOneWithEagerRelationships(id).map(dayCloseMapper::toDto);
    }

    /**
     * Delete the dayClose by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DayClose : {}", id);
        dayCloseRepository.deleteById(id);
        dayCloseSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the dayClose corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<DayCloseDTO> search(String query) {
        LOG.debug("Request to search DayCloses for query {}", query);
        try {
            return StreamSupport.stream(dayCloseSearchRepository.search(query).spliterator(), false).map(dayCloseMapper::toDto).toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

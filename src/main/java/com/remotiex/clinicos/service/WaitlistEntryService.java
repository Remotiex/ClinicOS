package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.WaitlistEntry;
import com.remotiex.clinicos.repository.WaitlistEntryRepository;
import com.remotiex.clinicos.repository.search.WaitlistEntrySearchRepository;
import com.remotiex.clinicos.service.dto.WaitlistEntryDTO;
import com.remotiex.clinicos.service.mapper.WaitlistEntryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.WaitlistEntry}.
 */
@Service
@Transactional
public class WaitlistEntryService {

    private static final Logger LOG = LoggerFactory.getLogger(WaitlistEntryService.class);

    private final WaitlistEntryRepository waitlistEntryRepository;

    private final WaitlistEntryMapper waitlistEntryMapper;

    private final WaitlistEntrySearchRepository waitlistEntrySearchRepository;

    public WaitlistEntryService(
        WaitlistEntryRepository waitlistEntryRepository,
        WaitlistEntryMapper waitlistEntryMapper,
        WaitlistEntrySearchRepository waitlistEntrySearchRepository
    ) {
        this.waitlistEntryRepository = waitlistEntryRepository;
        this.waitlistEntryMapper = waitlistEntryMapper;
        this.waitlistEntrySearchRepository = waitlistEntrySearchRepository;
    }

    /**
     * Save a waitlistEntry.
     *
     * @param waitlistEntryDTO the entity to save.
     * @return the persisted entity.
     */
    public WaitlistEntryDTO save(WaitlistEntryDTO waitlistEntryDTO) {
        LOG.debug("Request to save WaitlistEntry : {}", waitlistEntryDTO);
        WaitlistEntry waitlistEntry = waitlistEntryMapper.toEntity(waitlistEntryDTO);
        waitlistEntry = waitlistEntryRepository.save(waitlistEntry);
        waitlistEntrySearchRepository.index(waitlistEntry);
        return waitlistEntryMapper.toDto(waitlistEntry);
    }

    /**
     * Update a waitlistEntry.
     *
     * @param waitlistEntryDTO the entity to save.
     * @return the persisted entity.
     */
    public WaitlistEntryDTO update(WaitlistEntryDTO waitlistEntryDTO) {
        LOG.debug("Request to update WaitlistEntry : {}", waitlistEntryDTO);
        WaitlistEntry waitlistEntry = waitlistEntryMapper.toEntity(waitlistEntryDTO);
        waitlistEntry = waitlistEntryRepository.save(waitlistEntry);
        waitlistEntrySearchRepository.index(waitlistEntry);
        return waitlistEntryMapper.toDto(waitlistEntry);
    }

    /**
     * Partially update a waitlistEntry.
     *
     * @param waitlistEntryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WaitlistEntryDTO> partialUpdate(WaitlistEntryDTO waitlistEntryDTO) {
        LOG.debug("Request to partially update WaitlistEntry : {}", waitlistEntryDTO);

        return waitlistEntryRepository
            .findById(waitlistEntryDTO.getId())
            .map(existingWaitlistEntry -> {
                waitlistEntryMapper.partialUpdate(existingWaitlistEntry, waitlistEntryDTO);

                return existingWaitlistEntry;
            })
            .map(waitlistEntryRepository::save)
            .map(savedWaitlistEntry -> {
                waitlistEntrySearchRepository.index(savedWaitlistEntry);
                return savedWaitlistEntry;
            })
            .map(waitlistEntryMapper::toDto);
    }

    /**
     * Get all the waitlistEntries.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WaitlistEntryDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all WaitlistEntries");
        return waitlistEntryRepository.findAll(pageable).map(waitlistEntryMapper::toDto);
    }

    /**
     * Get one waitlistEntry by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WaitlistEntryDTO> findOne(Long id) {
        LOG.debug("Request to get WaitlistEntry : {}", id);
        return waitlistEntryRepository.findById(id).map(waitlistEntryMapper::toDto);
    }

    /**
     * Delete the waitlistEntry by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete WaitlistEntry : {}", id);
        waitlistEntryRepository.deleteById(id);
        waitlistEntrySearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the waitlistEntry corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WaitlistEntryDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of WaitlistEntries for query {}", query);
        return waitlistEntrySearchRepository.search(query, pageable).map(waitlistEntryMapper::toDto);
    }
}

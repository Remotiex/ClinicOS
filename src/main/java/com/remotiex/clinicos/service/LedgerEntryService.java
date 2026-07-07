package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.repository.LedgerEntryRepository;
import com.remotiex.clinicos.repository.search.LedgerEntrySearchRepository;
import com.remotiex.clinicos.service.dto.LedgerEntryDTO;
import com.remotiex.clinicos.service.mapper.LedgerEntryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.LedgerEntry}.
 */
@Service
@Transactional
public class LedgerEntryService {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerEntryService.class);

    private final LedgerEntryRepository ledgerEntryRepository;

    private final LedgerEntryMapper ledgerEntryMapper;

    private final LedgerEntrySearchRepository ledgerEntrySearchRepository;

    public LedgerEntryService(
        LedgerEntryRepository ledgerEntryRepository,
        LedgerEntryMapper ledgerEntryMapper,
        LedgerEntrySearchRepository ledgerEntrySearchRepository
    ) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerEntryMapper = ledgerEntryMapper;
        this.ledgerEntrySearchRepository = ledgerEntrySearchRepository;
    }

    /**
     * Save a ledgerEntry.
     *
     * @param ledgerEntryDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerEntryDTO save(LedgerEntryDTO ledgerEntryDTO) {
        LOG.debug("Request to save LedgerEntry : {}", ledgerEntryDTO);
        LedgerEntry ledgerEntry = ledgerEntryMapper.toEntity(ledgerEntryDTO);
        ledgerEntry = ledgerEntryRepository.save(ledgerEntry);
        ledgerEntrySearchRepository.index(ledgerEntry);
        return ledgerEntryMapper.toDto(ledgerEntry);
    }

    /**
     * Update a ledgerEntry.
     *
     * @param ledgerEntryDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerEntryDTO update(LedgerEntryDTO ledgerEntryDTO) {
        LOG.debug("Request to update LedgerEntry : {}", ledgerEntryDTO);
        LedgerEntry ledgerEntry = ledgerEntryMapper.toEntity(ledgerEntryDTO);
        ledgerEntry = ledgerEntryRepository.save(ledgerEntry);
        ledgerEntrySearchRepository.index(ledgerEntry);
        return ledgerEntryMapper.toDto(ledgerEntry);
    }

    /**
     * Partially update a ledgerEntry.
     *
     * @param ledgerEntryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<LedgerEntryDTO> partialUpdate(LedgerEntryDTO ledgerEntryDTO) {
        LOG.debug("Request to partially update LedgerEntry : {}", ledgerEntryDTO);

        return ledgerEntryRepository
            .findById(ledgerEntryDTO.getId())
            .map(existingLedgerEntry -> {
                ledgerEntryMapper.partialUpdate(existingLedgerEntry, ledgerEntryDTO);

                return existingLedgerEntry;
            })
            .map(ledgerEntryRepository::save)
            .map(savedLedgerEntry -> {
                ledgerEntrySearchRepository.index(savedLedgerEntry);
                return savedLedgerEntry;
            })
            .map(ledgerEntryMapper::toDto);
    }

    /**
     * Get one ledgerEntry by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<LedgerEntryDTO> findOne(Long id) {
        LOG.debug("Request to get LedgerEntry : {}", id);
        return ledgerEntryRepository.findById(id).map(ledgerEntryMapper::toDto);
    }

    /**
     * Delete the ledgerEntry by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete LedgerEntry : {}", id);
        ledgerEntryRepository.deleteById(id);
        ledgerEntrySearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the ledgerEntry corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<LedgerEntryDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of LedgerEntries for query {}", query);
        return ledgerEntrySearchRepository.search(query, pageable).map(ledgerEntryMapper::toDto);
    }
}

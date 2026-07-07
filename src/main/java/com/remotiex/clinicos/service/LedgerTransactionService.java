package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.repository.LedgerTransactionRepository;
import com.remotiex.clinicos.repository.search.LedgerTransactionSearchRepository;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.mapper.LedgerTransactionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.LedgerTransaction}.
 */
@Service
@Transactional
public class LedgerTransactionService {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerTransactionService.class);

    private final LedgerTransactionRepository ledgerTransactionRepository;

    private final LedgerTransactionMapper ledgerTransactionMapper;

    private final LedgerTransactionSearchRepository ledgerTransactionSearchRepository;

    public LedgerTransactionService(
        LedgerTransactionRepository ledgerTransactionRepository,
        LedgerTransactionMapper ledgerTransactionMapper,
        LedgerTransactionSearchRepository ledgerTransactionSearchRepository
    ) {
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.ledgerTransactionMapper = ledgerTransactionMapper;
        this.ledgerTransactionSearchRepository = ledgerTransactionSearchRepository;
    }

    /**
     * Save a ledgerTransaction.
     *
     * @param ledgerTransactionDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerTransactionDTO save(LedgerTransactionDTO ledgerTransactionDTO) {
        LOG.debug("Request to save LedgerTransaction : {}", ledgerTransactionDTO);
        LedgerTransaction ledgerTransaction = ledgerTransactionMapper.toEntity(ledgerTransactionDTO);
        ledgerTransaction = ledgerTransactionRepository.save(ledgerTransaction);
        ledgerTransactionSearchRepository.index(ledgerTransaction);
        return ledgerTransactionMapper.toDto(ledgerTransaction);
    }

    /**
     * Update a ledgerTransaction.
     *
     * @param ledgerTransactionDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerTransactionDTO update(LedgerTransactionDTO ledgerTransactionDTO) {
        LOG.debug("Request to update LedgerTransaction : {}", ledgerTransactionDTO);
        LedgerTransaction ledgerTransaction = ledgerTransactionMapper.toEntity(ledgerTransactionDTO);
        ledgerTransaction = ledgerTransactionRepository.save(ledgerTransaction);
        ledgerTransactionSearchRepository.index(ledgerTransaction);
        return ledgerTransactionMapper.toDto(ledgerTransaction);
    }

    /**
     * Partially update a ledgerTransaction.
     *
     * @param ledgerTransactionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<LedgerTransactionDTO> partialUpdate(LedgerTransactionDTO ledgerTransactionDTO) {
        LOG.debug("Request to partially update LedgerTransaction : {}", ledgerTransactionDTO);

        return ledgerTransactionRepository
            .findById(ledgerTransactionDTO.getId())
            .map(existingLedgerTransaction -> {
                ledgerTransactionMapper.partialUpdate(existingLedgerTransaction, ledgerTransactionDTO);

                return existingLedgerTransaction;
            })
            .map(ledgerTransactionRepository::save)
            .map(savedLedgerTransaction -> {
                ledgerTransactionSearchRepository.index(savedLedgerTransaction);
                return savedLedgerTransaction;
            })
            .map(ledgerTransactionMapper::toDto);
    }

    /**
     * Get one ledgerTransaction by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<LedgerTransactionDTO> findOne(Long id) {
        LOG.debug("Request to get LedgerTransaction : {}", id);
        return ledgerTransactionRepository.findById(id).map(ledgerTransactionMapper::toDto);
    }

    /**
     * Delete the ledgerTransaction by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete LedgerTransaction : {}", id);
        ledgerTransactionRepository.deleteById(id);
        ledgerTransactionSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the ledgerTransaction corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<LedgerTransactionDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of LedgerTransactions for query {}", query);
        return ledgerTransactionSearchRepository.search(query, pageable).map(ledgerTransactionMapper::toDto);
    }
}

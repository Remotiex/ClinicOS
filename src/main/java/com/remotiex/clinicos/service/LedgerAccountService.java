package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.repository.LedgerAccountRepository;
import com.remotiex.clinicos.repository.search.LedgerAccountSearchRepository;
import com.remotiex.clinicos.service.dto.LedgerAccountDTO;
import com.remotiex.clinicos.service.mapper.LedgerAccountMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.LedgerAccount}.
 */
@Service
@Transactional
public class LedgerAccountService {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerAccountService.class);

    private final LedgerAccountRepository ledgerAccountRepository;

    private final LedgerAccountMapper ledgerAccountMapper;

    private final LedgerAccountSearchRepository ledgerAccountSearchRepository;

    public LedgerAccountService(
        LedgerAccountRepository ledgerAccountRepository,
        LedgerAccountMapper ledgerAccountMapper,
        LedgerAccountSearchRepository ledgerAccountSearchRepository
    ) {
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.ledgerAccountMapper = ledgerAccountMapper;
        this.ledgerAccountSearchRepository = ledgerAccountSearchRepository;
    }

    /**
     * Save a ledgerAccount.
     *
     * @param ledgerAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerAccountDTO save(LedgerAccountDTO ledgerAccountDTO) {
        LOG.debug("Request to save LedgerAccount : {}", ledgerAccountDTO);
        LedgerAccount ledgerAccount = ledgerAccountMapper.toEntity(ledgerAccountDTO);
        ledgerAccount = ledgerAccountRepository.save(ledgerAccount);
        ledgerAccountSearchRepository.index(ledgerAccount);
        return ledgerAccountMapper.toDto(ledgerAccount);
    }

    /**
     * Update a ledgerAccount.
     *
     * @param ledgerAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public LedgerAccountDTO update(LedgerAccountDTO ledgerAccountDTO) {
        LOG.debug("Request to update LedgerAccount : {}", ledgerAccountDTO);
        LedgerAccount ledgerAccount = ledgerAccountMapper.toEntity(ledgerAccountDTO);
        ledgerAccount = ledgerAccountRepository.save(ledgerAccount);
        ledgerAccountSearchRepository.index(ledgerAccount);
        return ledgerAccountMapper.toDto(ledgerAccount);
    }

    /**
     * Partially update a ledgerAccount.
     *
     * @param ledgerAccountDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<LedgerAccountDTO> partialUpdate(LedgerAccountDTO ledgerAccountDTO) {
        LOG.debug("Request to partially update LedgerAccount : {}", ledgerAccountDTO);

        return ledgerAccountRepository
            .findById(ledgerAccountDTO.getId())
            .map(existingLedgerAccount -> {
                ledgerAccountMapper.partialUpdate(existingLedgerAccount, ledgerAccountDTO);

                return existingLedgerAccount;
            })
            .map(ledgerAccountRepository::save)
            .map(savedLedgerAccount -> {
                ledgerAccountSearchRepository.index(savedLedgerAccount);
                return savedLedgerAccount;
            })
            .map(ledgerAccountMapper::toDto);
    }

    /**
     * Get all the ledgerAccounts.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<LedgerAccountDTO> findAll() {
        LOG.debug("Request to get all LedgerAccounts");
        return ledgerAccountRepository.findAll().stream().map(ledgerAccountMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the ledgerAccounts with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<LedgerAccountDTO> findAllWithEagerRelationships(Pageable pageable) {
        return ledgerAccountRepository.findAllWithEagerRelationships(pageable).map(ledgerAccountMapper::toDto);
    }

    /**
     * Get one ledgerAccount by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<LedgerAccountDTO> findOne(Long id) {
        LOG.debug("Request to get LedgerAccount : {}", id);
        return ledgerAccountRepository.findOneWithEagerRelationships(id).map(ledgerAccountMapper::toDto);
    }

    /**
     * Delete the ledgerAccount by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete LedgerAccount : {}", id);
        ledgerAccountRepository.deleteById(id);
        ledgerAccountSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the ledgerAccount corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<LedgerAccountDTO> search(String query) {
        LOG.debug("Request to search LedgerAccounts for query {}", query);
        try {
            return StreamSupport.stream(ledgerAccountSearchRepository.search(query).spliterator(), false)
                .map(ledgerAccountMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

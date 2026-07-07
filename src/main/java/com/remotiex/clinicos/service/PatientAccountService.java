package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.repository.PatientAccountRepository;
import com.remotiex.clinicos.repository.search.PatientAccountSearchRepository;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import com.remotiex.clinicos.service.mapper.PatientAccountMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.PatientAccount}.
 */
@Service
@Transactional
public class PatientAccountService {

    private static final Logger LOG = LoggerFactory.getLogger(PatientAccountService.class);

    private final PatientAccountRepository patientAccountRepository;

    private final PatientAccountMapper patientAccountMapper;

    private final PatientAccountSearchRepository patientAccountSearchRepository;

    public PatientAccountService(
        PatientAccountRepository patientAccountRepository,
        PatientAccountMapper patientAccountMapper,
        PatientAccountSearchRepository patientAccountSearchRepository
    ) {
        this.patientAccountRepository = patientAccountRepository;
        this.patientAccountMapper = patientAccountMapper;
        this.patientAccountSearchRepository = patientAccountSearchRepository;
    }

    /**
     * Save a patientAccount.
     *
     * @param patientAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public PatientAccountDTO save(PatientAccountDTO patientAccountDTO) {
        LOG.debug("Request to save PatientAccount : {}", patientAccountDTO);
        PatientAccount patientAccount = patientAccountMapper.toEntity(patientAccountDTO);
        patientAccount = patientAccountRepository.save(patientAccount);
        patientAccountSearchRepository.index(patientAccount);
        return patientAccountMapper.toDto(patientAccount);
    }

    /**
     * Update a patientAccount.
     *
     * @param patientAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public PatientAccountDTO update(PatientAccountDTO patientAccountDTO) {
        LOG.debug("Request to update PatientAccount : {}", patientAccountDTO);
        PatientAccount patientAccount = patientAccountMapper.toEntity(patientAccountDTO);
        patientAccount = patientAccountRepository.save(patientAccount);
        patientAccountSearchRepository.index(patientAccount);
        return patientAccountMapper.toDto(patientAccount);
    }

    /**
     * Partially update a patientAccount.
     *
     * @param patientAccountDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PatientAccountDTO> partialUpdate(PatientAccountDTO patientAccountDTO) {
        LOG.debug("Request to partially update PatientAccount : {}", patientAccountDTO);

        return patientAccountRepository
            .findById(patientAccountDTO.getId())
            .map(existingPatientAccount -> {
                patientAccountMapper.partialUpdate(existingPatientAccount, patientAccountDTO);

                return existingPatientAccount;
            })
            .map(patientAccountRepository::save)
            .map(savedPatientAccount -> {
                patientAccountSearchRepository.index(savedPatientAccount);
                return savedPatientAccount;
            })
            .map(patientAccountMapper::toDto);
    }

    /**
     * Get all the patientAccounts with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PatientAccountDTO> findAllWithEagerRelationships(Pageable pageable) {
        return patientAccountRepository.findAllWithEagerRelationships(pageable).map(patientAccountMapper::toDto);
    }

    /**
     * Get one patientAccount by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PatientAccountDTO> findOne(Long id) {
        LOG.debug("Request to get PatientAccount : {}", id);
        return patientAccountRepository.findOneWithEagerRelationships(id).map(patientAccountMapper::toDto);
    }

    /**
     * Delete the patientAccount by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PatientAccount : {}", id);
        patientAccountRepository.deleteById(id);
        patientAccountSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the patientAccount corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PatientAccountDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of PatientAccounts for query {}", query);
        return patientAccountSearchRepository.search(query, pageable).map(patientAccountMapper::toDto);
    }
}

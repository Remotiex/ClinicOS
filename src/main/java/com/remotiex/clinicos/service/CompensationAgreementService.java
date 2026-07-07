package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.repository.CompensationAgreementRepository;
import com.remotiex.clinicos.repository.search.CompensationAgreementSearchRepository;
import com.remotiex.clinicos.service.dto.CompensationAgreementDTO;
import com.remotiex.clinicos.service.mapper.CompensationAgreementMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.CompensationAgreement}.
 */
@Service
@Transactional
public class CompensationAgreementService {

    private static final Logger LOG = LoggerFactory.getLogger(CompensationAgreementService.class);

    private final CompensationAgreementRepository compensationAgreementRepository;

    private final CompensationAgreementMapper compensationAgreementMapper;

    private final CompensationAgreementSearchRepository compensationAgreementSearchRepository;

    public CompensationAgreementService(
        CompensationAgreementRepository compensationAgreementRepository,
        CompensationAgreementMapper compensationAgreementMapper,
        CompensationAgreementSearchRepository compensationAgreementSearchRepository
    ) {
        this.compensationAgreementRepository = compensationAgreementRepository;
        this.compensationAgreementMapper = compensationAgreementMapper;
        this.compensationAgreementSearchRepository = compensationAgreementSearchRepository;
    }

    /**
     * Save a compensationAgreement.
     *
     * @param compensationAgreementDTO the entity to save.
     * @return the persisted entity.
     */
    public CompensationAgreementDTO save(CompensationAgreementDTO compensationAgreementDTO) {
        LOG.debug("Request to save CompensationAgreement : {}", compensationAgreementDTO);
        CompensationAgreement compensationAgreement = compensationAgreementMapper.toEntity(compensationAgreementDTO);
        compensationAgreement = compensationAgreementRepository.save(compensationAgreement);
        compensationAgreementSearchRepository.index(compensationAgreement);
        return compensationAgreementMapper.toDto(compensationAgreement);
    }

    /**
     * Update a compensationAgreement.
     *
     * @param compensationAgreementDTO the entity to save.
     * @return the persisted entity.
     */
    public CompensationAgreementDTO update(CompensationAgreementDTO compensationAgreementDTO) {
        LOG.debug("Request to update CompensationAgreement : {}", compensationAgreementDTO);
        CompensationAgreement compensationAgreement = compensationAgreementMapper.toEntity(compensationAgreementDTO);
        compensationAgreement = compensationAgreementRepository.save(compensationAgreement);
        compensationAgreementSearchRepository.index(compensationAgreement);
        return compensationAgreementMapper.toDto(compensationAgreement);
    }

    /**
     * Partially update a compensationAgreement.
     *
     * @param compensationAgreementDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CompensationAgreementDTO> partialUpdate(CompensationAgreementDTO compensationAgreementDTO) {
        LOG.debug("Request to partially update CompensationAgreement : {}", compensationAgreementDTO);

        return compensationAgreementRepository
            .findById(compensationAgreementDTO.getId())
            .map(existingCompensationAgreement -> {
                compensationAgreementMapper.partialUpdate(existingCompensationAgreement, compensationAgreementDTO);

                return existingCompensationAgreement;
            })
            .map(compensationAgreementRepository::save)
            .map(savedCompensationAgreement -> {
                compensationAgreementSearchRepository.index(savedCompensationAgreement);
                return savedCompensationAgreement;
            })
            .map(compensationAgreementMapper::toDto);
    }

    /**
     * Get all the compensationAgreements.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<CompensationAgreementDTO> findAll() {
        LOG.debug("Request to get all CompensationAgreements");
        return compensationAgreementRepository
            .findAll()
            .stream()
            .map(compensationAgreementMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the compensationAgreements with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<CompensationAgreementDTO> findAllWithEagerRelationships(Pageable pageable) {
        return compensationAgreementRepository.findAllWithEagerRelationships(pageable).map(compensationAgreementMapper::toDto);
    }

    /**
     * Get one compensationAgreement by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CompensationAgreementDTO> findOne(Long id) {
        LOG.debug("Request to get CompensationAgreement : {}", id);
        return compensationAgreementRepository.findOneWithEagerRelationships(id).map(compensationAgreementMapper::toDto);
    }

    /**
     * Delete the compensationAgreement by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete CompensationAgreement : {}", id);
        compensationAgreementRepository.deleteById(id);
        compensationAgreementSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the compensationAgreement corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<CompensationAgreementDTO> search(String query) {
        LOG.debug("Request to search CompensationAgreements for query {}", query);
        try {
            return StreamSupport.stream(compensationAgreementSearchRepository.search(query).spliterator(), false)
                .map(compensationAgreementMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

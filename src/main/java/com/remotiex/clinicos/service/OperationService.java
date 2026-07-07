package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.Operation;
import com.remotiex.clinicos.repository.OperationRepository;
import com.remotiex.clinicos.repository.search.OperationSearchRepository;
import com.remotiex.clinicos.service.dto.OperationDTO;
import com.remotiex.clinicos.service.mapper.OperationMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.Operation}.
 */
@Service
@Transactional
public class OperationService {

    private static final Logger LOG = LoggerFactory.getLogger(OperationService.class);

    private final OperationRepository operationRepository;

    private final OperationMapper operationMapper;

    private final OperationSearchRepository operationSearchRepository;

    public OperationService(
        OperationRepository operationRepository,
        OperationMapper operationMapper,
        OperationSearchRepository operationSearchRepository
    ) {
        this.operationRepository = operationRepository;
        this.operationMapper = operationMapper;
        this.operationSearchRepository = operationSearchRepository;
    }

    /**
     * Save a operation.
     *
     * @param operationDTO the entity to save.
     * @return the persisted entity.
     */
    public OperationDTO save(OperationDTO operationDTO) {
        LOG.debug("Request to save Operation : {}", operationDTO);
        Operation operation = operationMapper.toEntity(operationDTO);
        operation = operationRepository.save(operation);
        operationSearchRepository.index(operation);
        return operationMapper.toDto(operation);
    }

    /**
     * Update a operation.
     *
     * @param operationDTO the entity to save.
     * @return the persisted entity.
     */
    public OperationDTO update(OperationDTO operationDTO) {
        LOG.debug("Request to update Operation : {}", operationDTO);
        Operation operation = operationMapper.toEntity(operationDTO);
        operation = operationRepository.save(operation);
        operationSearchRepository.index(operation);
        return operationMapper.toDto(operation);
    }

    /**
     * Partially update a operation.
     *
     * @param operationDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OperationDTO> partialUpdate(OperationDTO operationDTO) {
        LOG.debug("Request to partially update Operation : {}", operationDTO);

        return operationRepository
            .findById(operationDTO.getId())
            .map(existingOperation -> {
                operationMapper.partialUpdate(existingOperation, operationDTO);

                return existingOperation;
            })
            .map(operationRepository::save)
            .map(savedOperation -> {
                operationSearchRepository.index(savedOperation);
                return savedOperation;
            })
            .map(operationMapper::toDto);
    }

    /**
     * Get all the operations.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<OperationDTO> findAll() {
        LOG.debug("Request to get all Operations");
        return operationRepository.findAll().stream().map(operationMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the operations with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<OperationDTO> findAllWithEagerRelationships(Pageable pageable) {
        return operationRepository.findAllWithEagerRelationships(pageable).map(operationMapper::toDto);
    }

    /**
     * Get one operation by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OperationDTO> findOne(Long id) {
        LOG.debug("Request to get Operation : {}", id);
        return operationRepository.findOneWithEagerRelationships(id).map(operationMapper::toDto);
    }

    /**
     * Delete the operation by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Operation : {}", id);
        operationRepository.deleteById(id);
        operationSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the operation corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<OperationDTO> search(String query) {
        LOG.debug("Request to search Operations for query {}", query);
        try {
            return StreamSupport.stream(operationSearchRepository.search(query).spliterator(), false).map(operationMapper::toDto).toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

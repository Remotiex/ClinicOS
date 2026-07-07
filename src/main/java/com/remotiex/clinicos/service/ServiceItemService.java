package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.repository.ServiceItemRepository;
import com.remotiex.clinicos.repository.search.ServiceItemSearchRepository;
import com.remotiex.clinicos.service.dto.ServiceItemDTO;
import com.remotiex.clinicos.service.mapper.ServiceItemMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ServiceItem}.
 */
@Service
@Transactional
public class ServiceItemService {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceItemService.class);

    private final ServiceItemRepository serviceItemRepository;

    private final ServiceItemMapper serviceItemMapper;

    private final ServiceItemSearchRepository serviceItemSearchRepository;

    public ServiceItemService(
        ServiceItemRepository serviceItemRepository,
        ServiceItemMapper serviceItemMapper,
        ServiceItemSearchRepository serviceItemSearchRepository
    ) {
        this.serviceItemRepository = serviceItemRepository;
        this.serviceItemMapper = serviceItemMapper;
        this.serviceItemSearchRepository = serviceItemSearchRepository;
    }

    /**
     * Save a serviceItem.
     *
     * @param serviceItemDTO the entity to save.
     * @return the persisted entity.
     */
    public ServiceItemDTO save(ServiceItemDTO serviceItemDTO) {
        LOG.debug("Request to save ServiceItem : {}", serviceItemDTO);
        ServiceItem serviceItem = serviceItemMapper.toEntity(serviceItemDTO);
        serviceItem = serviceItemRepository.save(serviceItem);
        serviceItemSearchRepository.index(serviceItem);
        return serviceItemMapper.toDto(serviceItem);
    }

    /**
     * Update a serviceItem.
     *
     * @param serviceItemDTO the entity to save.
     * @return the persisted entity.
     */
    public ServiceItemDTO update(ServiceItemDTO serviceItemDTO) {
        LOG.debug("Request to update ServiceItem : {}", serviceItemDTO);
        ServiceItem serviceItem = serviceItemMapper.toEntity(serviceItemDTO);
        serviceItem = serviceItemRepository.save(serviceItem);
        serviceItemSearchRepository.index(serviceItem);
        return serviceItemMapper.toDto(serviceItem);
    }

    /**
     * Partially update a serviceItem.
     *
     * @param serviceItemDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ServiceItemDTO> partialUpdate(ServiceItemDTO serviceItemDTO) {
        LOG.debug("Request to partially update ServiceItem : {}", serviceItemDTO);

        return serviceItemRepository
            .findById(serviceItemDTO.getId())
            .map(existingServiceItem -> {
                serviceItemMapper.partialUpdate(existingServiceItem, serviceItemDTO);

                return existingServiceItem;
            })
            .map(serviceItemRepository::save)
            .map(savedServiceItem -> {
                serviceItemSearchRepository.index(savedServiceItem);
                return savedServiceItem;
            })
            .map(serviceItemMapper::toDto);
    }

    /**
     * Get all the serviceItems.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ServiceItemDTO> findAll() {
        LOG.debug("Request to get all ServiceItems");
        return serviceItemRepository.findAll().stream().map(serviceItemMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the serviceItems with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ServiceItemDTO> findAllWithEagerRelationships(Pageable pageable) {
        return serviceItemRepository.findAllWithEagerRelationships(pageable).map(serviceItemMapper::toDto);
    }

    /**
     * Get one serviceItem by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ServiceItemDTO> findOne(Long id) {
        LOG.debug("Request to get ServiceItem : {}", id);
        return serviceItemRepository.findOneWithEagerRelationships(id).map(serviceItemMapper::toDto);
    }

    /**
     * Delete the serviceItem by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ServiceItem : {}", id);
        serviceItemRepository.deleteById(id);
        serviceItemSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the serviceItem corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ServiceItemDTO> search(String query) {
        LOG.debug("Request to search ServiceItems for query {}", query);
        try {
            return StreamSupport.stream(serviceItemSearchRepository.search(query).spliterator(), false)
                .map(serviceItemMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

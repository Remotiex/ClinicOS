package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.repository.ClinicMessageRepository;
import com.remotiex.clinicos.repository.search.ClinicMessageSearchRepository;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
import com.remotiex.clinicos.service.mapper.ClinicMessageMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ClinicMessage}.
 */
@Service
@Transactional
public class ClinicMessageService {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicMessageService.class);

    private final ClinicMessageRepository clinicMessageRepository;

    private final ClinicMessageMapper clinicMessageMapper;

    private final ClinicMessageSearchRepository clinicMessageSearchRepository;

    public ClinicMessageService(
        ClinicMessageRepository clinicMessageRepository,
        ClinicMessageMapper clinicMessageMapper,
        ClinicMessageSearchRepository clinicMessageSearchRepository
    ) {
        this.clinicMessageRepository = clinicMessageRepository;
        this.clinicMessageMapper = clinicMessageMapper;
        this.clinicMessageSearchRepository = clinicMessageSearchRepository;
    }

    /**
     * Save a clinicMessage.
     *
     * @param clinicMessageDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicMessageDTO save(ClinicMessageDTO clinicMessageDTO) {
        LOG.debug("Request to save ClinicMessage : {}", clinicMessageDTO);
        ClinicMessage clinicMessage = clinicMessageMapper.toEntity(clinicMessageDTO);
        clinicMessage = clinicMessageRepository.save(clinicMessage);
        clinicMessageSearchRepository.index(clinicMessage);
        return clinicMessageMapper.toDto(clinicMessage);
    }

    /**
     * Update a clinicMessage.
     *
     * @param clinicMessageDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicMessageDTO update(ClinicMessageDTO clinicMessageDTO) {
        LOG.debug("Request to update ClinicMessage : {}", clinicMessageDTO);
        ClinicMessage clinicMessage = clinicMessageMapper.toEntity(clinicMessageDTO);
        clinicMessage = clinicMessageRepository.save(clinicMessage);
        clinicMessageSearchRepository.index(clinicMessage);
        return clinicMessageMapper.toDto(clinicMessage);
    }

    /**
     * Partially update a clinicMessage.
     *
     * @param clinicMessageDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ClinicMessageDTO> partialUpdate(ClinicMessageDTO clinicMessageDTO) {
        LOG.debug("Request to partially update ClinicMessage : {}", clinicMessageDTO);

        return clinicMessageRepository
            .findById(clinicMessageDTO.getId())
            .map(existingClinicMessage -> {
                clinicMessageMapper.partialUpdate(existingClinicMessage, clinicMessageDTO);

                return existingClinicMessage;
            })
            .map(clinicMessageRepository::save)
            .map(savedClinicMessage -> {
                clinicMessageSearchRepository.index(savedClinicMessage);
                return savedClinicMessage;
            })
            .map(clinicMessageMapper::toDto);
    }

    /**
     * Get one clinicMessage by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ClinicMessageDTO> findOne(Long id) {
        LOG.debug("Request to get ClinicMessage : {}", id);
        return clinicMessageRepository.findById(id).map(clinicMessageMapper::toDto);
    }

    /**
     * Delete the clinicMessage by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ClinicMessage : {}", id);
        clinicMessageRepository.deleteById(id);
        clinicMessageSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the clinicMessage corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ClinicMessageDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of ClinicMessages for query {}", query);
        return clinicMessageSearchRepository.search(query, pageable).map(clinicMessageMapper::toDto);
    }
}

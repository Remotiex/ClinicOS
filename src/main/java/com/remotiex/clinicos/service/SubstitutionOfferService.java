package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.SubstitutionOffer;
import com.remotiex.clinicos.repository.SubstitutionOfferRepository;
import com.remotiex.clinicos.repository.search.SubstitutionOfferSearchRepository;
import com.remotiex.clinicos.service.dto.SubstitutionOfferDTO;
import com.remotiex.clinicos.service.mapper.SubstitutionOfferMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.SubstitutionOffer}.
 */
@Service
@Transactional
public class SubstitutionOfferService {

    private static final Logger LOG = LoggerFactory.getLogger(SubstitutionOfferService.class);

    private final SubstitutionOfferRepository substitutionOfferRepository;

    private final SubstitutionOfferMapper substitutionOfferMapper;

    private final SubstitutionOfferSearchRepository substitutionOfferSearchRepository;

    public SubstitutionOfferService(
        SubstitutionOfferRepository substitutionOfferRepository,
        SubstitutionOfferMapper substitutionOfferMapper,
        SubstitutionOfferSearchRepository substitutionOfferSearchRepository
    ) {
        this.substitutionOfferRepository = substitutionOfferRepository;
        this.substitutionOfferMapper = substitutionOfferMapper;
        this.substitutionOfferSearchRepository = substitutionOfferSearchRepository;
    }

    /**
     * Save a substitutionOffer.
     *
     * @param substitutionOfferDTO the entity to save.
     * @return the persisted entity.
     */
    public SubstitutionOfferDTO save(SubstitutionOfferDTO substitutionOfferDTO) {
        LOG.debug("Request to save SubstitutionOffer : {}", substitutionOfferDTO);
        SubstitutionOffer substitutionOffer = substitutionOfferMapper.toEntity(substitutionOfferDTO);
        substitutionOffer = substitutionOfferRepository.save(substitutionOffer);
        substitutionOfferSearchRepository.index(substitutionOffer);
        return substitutionOfferMapper.toDto(substitutionOffer);
    }

    /**
     * Update a substitutionOffer.
     *
     * @param substitutionOfferDTO the entity to save.
     * @return the persisted entity.
     */
    public SubstitutionOfferDTO update(SubstitutionOfferDTO substitutionOfferDTO) {
        LOG.debug("Request to update SubstitutionOffer : {}", substitutionOfferDTO);
        SubstitutionOffer substitutionOffer = substitutionOfferMapper.toEntity(substitutionOfferDTO);
        substitutionOffer = substitutionOfferRepository.save(substitutionOffer);
        substitutionOfferSearchRepository.index(substitutionOffer);
        return substitutionOfferMapper.toDto(substitutionOffer);
    }

    /**
     * Partially update a substitutionOffer.
     *
     * @param substitutionOfferDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SubstitutionOfferDTO> partialUpdate(SubstitutionOfferDTO substitutionOfferDTO) {
        LOG.debug("Request to partially update SubstitutionOffer : {}", substitutionOfferDTO);

        return substitutionOfferRepository
            .findById(substitutionOfferDTO.getId())
            .map(existingSubstitutionOffer -> {
                substitutionOfferMapper.partialUpdate(existingSubstitutionOffer, substitutionOfferDTO);

                return existingSubstitutionOffer;
            })
            .map(substitutionOfferRepository::save)
            .map(savedSubstitutionOffer -> {
                substitutionOfferSearchRepository.index(savedSubstitutionOffer);
                return savedSubstitutionOffer;
            })
            .map(substitutionOfferMapper::toDto);
    }

    /**
     * Get all the substitutionOffers.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<SubstitutionOfferDTO> findAll() {
        LOG.debug("Request to get all SubstitutionOffers");
        return substitutionOfferRepository
            .findAll()
            .stream()
            .map(substitutionOfferMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one substitutionOffer by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SubstitutionOfferDTO> findOne(Long id) {
        LOG.debug("Request to get SubstitutionOffer : {}", id);
        return substitutionOfferRepository.findById(id).map(substitutionOfferMapper::toDto);
    }

    /**
     * Delete the substitutionOffer by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SubstitutionOffer : {}", id);
        substitutionOfferRepository.deleteById(id);
        substitutionOfferSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the substitutionOffer corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<SubstitutionOfferDTO> search(String query) {
        LOG.debug("Request to search SubstitutionOffers for query {}", query);
        try {
            return StreamSupport.stream(substitutionOfferSearchRepository.search(query).spliterator(), false)
                .map(substitutionOfferMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

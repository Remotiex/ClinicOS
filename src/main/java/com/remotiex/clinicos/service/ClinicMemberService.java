package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.search.ClinicMemberSearchRepository;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.mapper.ClinicMemberMapper;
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
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.ClinicMember}.
 */
@Service
@Transactional
public class ClinicMemberService {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicMemberService.class);

    private final ClinicMemberRepository clinicMemberRepository;

    private final ClinicMemberMapper clinicMemberMapper;

    private final ClinicMemberSearchRepository clinicMemberSearchRepository;

    public ClinicMemberService(
        ClinicMemberRepository clinicMemberRepository,
        ClinicMemberMapper clinicMemberMapper,
        ClinicMemberSearchRepository clinicMemberSearchRepository
    ) {
        this.clinicMemberRepository = clinicMemberRepository;
        this.clinicMemberMapper = clinicMemberMapper;
        this.clinicMemberSearchRepository = clinicMemberSearchRepository;
    }

    /**
     * Save a clinicMember.
     *
     * @param clinicMemberDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicMemberDTO save(ClinicMemberDTO clinicMemberDTO) {
        LOG.debug("Request to save ClinicMember : {}", clinicMemberDTO);
        ClinicMember clinicMember = clinicMemberMapper.toEntity(clinicMemberDTO);
        clinicMember = clinicMemberRepository.save(clinicMember);
        clinicMemberSearchRepository.index(clinicMember);
        return clinicMemberMapper.toDto(clinicMember);
    }

    /**
     * Update a clinicMember.
     *
     * @param clinicMemberDTO the entity to save.
     * @return the persisted entity.
     */
    public ClinicMemberDTO update(ClinicMemberDTO clinicMemberDTO) {
        LOG.debug("Request to update ClinicMember : {}", clinicMemberDTO);
        ClinicMember clinicMember = clinicMemberMapper.toEntity(clinicMemberDTO);
        clinicMember = clinicMemberRepository.save(clinicMember);
        clinicMemberSearchRepository.index(clinicMember);
        return clinicMemberMapper.toDto(clinicMember);
    }

    /**
     * Partially update a clinicMember.
     *
     * @param clinicMemberDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ClinicMemberDTO> partialUpdate(ClinicMemberDTO clinicMemberDTO) {
        LOG.debug("Request to partially update ClinicMember : {}", clinicMemberDTO);

        return clinicMemberRepository
            .findById(clinicMemberDTO.getId())
            .map(existingClinicMember -> {
                clinicMemberMapper.partialUpdate(existingClinicMember, clinicMemberDTO);

                return existingClinicMember;
            })
            .map(clinicMemberRepository::save)
            .map(savedClinicMember -> {
                clinicMemberSearchRepository.index(savedClinicMember);
                return savedClinicMember;
            })
            .map(clinicMemberMapper::toDto);
    }

    /**
     * Get all the clinicMembers.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicMemberDTO> findAll() {
        LOG.debug("Request to get all ClinicMembers");
        return clinicMemberRepository.findAll().stream().map(clinicMemberMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the clinicMembers with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ClinicMemberDTO> findAllWithEagerRelationships(Pageable pageable) {
        return clinicMemberRepository.findAllWithEagerRelationships(pageable).map(clinicMemberMapper::toDto);
    }

    /**
     * Get one clinicMember by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ClinicMemberDTO> findOne(Long id) {
        LOG.debug("Request to get ClinicMember : {}", id);
        return clinicMemberRepository.findOneWithEagerRelationships(id).map(clinicMemberMapper::toDto);
    }

    /**
     * Delete the clinicMember by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ClinicMember : {}", id);
        clinicMemberRepository.deleteById(id);
        clinicMemberSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the clinicMember corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ClinicMemberDTO> search(String query) {
        LOG.debug("Request to search ClinicMembers for query {}", query);
        try {
            return StreamSupport.stream(clinicMemberSearchRepository.search(query).spliterator(), false)
                .map(clinicMemberMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

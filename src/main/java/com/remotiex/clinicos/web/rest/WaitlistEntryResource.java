package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.WaitlistEntryRepository;
import com.remotiex.clinicos.service.WaitlistEntryService;
import com.remotiex.clinicos.service.dto.WaitlistEntryDTO;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.remotiex.clinicos.domain.WaitlistEntry}.
 */
@RestController
@RequestMapping("/api/waitlist-entries")
public class WaitlistEntryResource {

    private static final Logger LOG = LoggerFactory.getLogger(WaitlistEntryResource.class);

    private static final String ENTITY_NAME = "waitlistEntry";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final WaitlistEntryService waitlistEntryService;

    private final WaitlistEntryRepository waitlistEntryRepository;

    public WaitlistEntryResource(WaitlistEntryService waitlistEntryService, WaitlistEntryRepository waitlistEntryRepository) {
        this.waitlistEntryService = waitlistEntryService;
        this.waitlistEntryRepository = waitlistEntryRepository;
    }

    /**
     * {@code POST  /waitlist-entries} : Create a new waitlistEntry.
     *
     * @param waitlistEntryDTO the waitlistEntryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new waitlistEntryDTO, or with status {@code 400 (Bad Request)} if the waitlistEntry has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<WaitlistEntryDTO> createWaitlistEntry(@Valid @RequestBody WaitlistEntryDTO waitlistEntryDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save WaitlistEntry : {}", waitlistEntryDTO);
        if (waitlistEntryDTO.getId() != null) {
            throw new BadRequestAlertException("A new waitlistEntry cannot already have an ID", ENTITY_NAME, "idexists");
        }
        waitlistEntryDTO = waitlistEntryService.save(waitlistEntryDTO);
        return ResponseEntity.created(new URI("/api/waitlist-entries/" + waitlistEntryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, waitlistEntryDTO.getId().toString()))
            .body(waitlistEntryDTO);
    }

    /**
     * {@code PUT  /waitlist-entries/:id} : Updates an existing waitlistEntry.
     *
     * @param id the id of the waitlistEntryDTO to save.
     * @param waitlistEntryDTO the waitlistEntryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated waitlistEntryDTO,
     * or with status {@code 400 (Bad Request)} if the waitlistEntryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the waitlistEntryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<WaitlistEntryDTO> updateWaitlistEntry(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody WaitlistEntryDTO waitlistEntryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update WaitlistEntry : {}, {}", id, waitlistEntryDTO);
        if (waitlistEntryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, waitlistEntryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!waitlistEntryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        waitlistEntryDTO = waitlistEntryService.update(waitlistEntryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, waitlistEntryDTO.getId().toString()))
            .body(waitlistEntryDTO);
    }

    /**
     * {@code PATCH  /waitlist-entries/:id} : Partial updates given fields of an existing waitlistEntry, field will ignore if it is null
     *
     * @param id the id of the waitlistEntryDTO to save.
     * @param waitlistEntryDTO the waitlistEntryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated waitlistEntryDTO,
     * or with status {@code 400 (Bad Request)} if the waitlistEntryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the waitlistEntryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the waitlistEntryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<WaitlistEntryDTO> partialUpdateWaitlistEntry(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody WaitlistEntryDTO waitlistEntryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update WaitlistEntry partially : {}, {}", id, waitlistEntryDTO);
        if (waitlistEntryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, waitlistEntryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!waitlistEntryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<WaitlistEntryDTO> result = waitlistEntryService.partialUpdate(waitlistEntryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, waitlistEntryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /waitlist-entries} : get all the Waitlist Entries.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Waitlist Entries in body.
     */
    @GetMapping("")
    public ResponseEntity<List<WaitlistEntryDTO>> getAllWaitlistEntries(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of WaitlistEntries");
        Page<WaitlistEntryDTO> page = waitlistEntryService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /waitlist-entries/:id} : get the "id" waitlistEntry.
     *
     * @param id the id of the waitlistEntryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the waitlistEntryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<WaitlistEntryDTO> getWaitlistEntry(@PathVariable("id") Long id) {
        LOG.debug("REST request to get WaitlistEntry : {}", id);
        Optional<WaitlistEntryDTO> waitlistEntryDTO = waitlistEntryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(waitlistEntryDTO);
    }

    /**
     * {@code DELETE  /waitlist-entries/:id} : delete the "id" waitlistEntry.
     *
     * @param id the id of the waitlistEntryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWaitlistEntry(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete WaitlistEntry : {}", id);
        waitlistEntryService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /waitlist-entries/_search?query=:query} : search for the waitlistEntry corresponding
     * to the query.
     *
     * @param query the query of the waitlistEntry search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<WaitlistEntryDTO>> searchWaitlistEntries(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of WaitlistEntries for query {}", query);
        try {
            Page<WaitlistEntryDTO> page = waitlistEntryService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

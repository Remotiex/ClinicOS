package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ClinicMessageRepository;
import com.remotiex.clinicos.service.ClinicMessageQueryService;
import com.remotiex.clinicos.service.ClinicMessageService;
import com.remotiex.clinicos.service.criteria.ClinicMessageCriteria;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ClinicMessage}.
 */
@RestController
@RequestMapping("/api/clinic-messages")
public class ClinicMessageResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicMessageResource.class);

    private static final String ENTITY_NAME = "clinicMessage";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ClinicMessageService clinicMessageService;

    private final ClinicMessageRepository clinicMessageRepository;

    private final ClinicMessageQueryService clinicMessageQueryService;

    public ClinicMessageResource(
        ClinicMessageService clinicMessageService,
        ClinicMessageRepository clinicMessageRepository,
        ClinicMessageQueryService clinicMessageQueryService
    ) {
        this.clinicMessageService = clinicMessageService;
        this.clinicMessageRepository = clinicMessageRepository;
        this.clinicMessageQueryService = clinicMessageQueryService;
    }

    /**
     * {@code POST  /clinic-messages} : Create a new clinicMessage.
     *
     * @param clinicMessageDTO the clinicMessageDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new clinicMessageDTO, or with status {@code 400 (Bad Request)} if the clinicMessage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ClinicMessageDTO> createClinicMessage(@Valid @RequestBody ClinicMessageDTO clinicMessageDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ClinicMessage : {}", clinicMessageDTO);
        if (clinicMessageDTO.getId() != null) {
            throw new BadRequestAlertException("A new clinicMessage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        clinicMessageDTO = clinicMessageService.save(clinicMessageDTO);
        return ResponseEntity.created(new URI("/api/clinic-messages/" + clinicMessageDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, clinicMessageDTO.getId().toString()))
            .body(clinicMessageDTO);
    }

    /**
     * {@code PUT  /clinic-messages/:id} : Updates an existing clinicMessage.
     *
     * @param id the id of the clinicMessageDTO to save.
     * @param clinicMessageDTO the clinicMessageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicMessageDTO,
     * or with status {@code 400 (Bad Request)} if the clinicMessageDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the clinicMessageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClinicMessageDTO> updateClinicMessage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ClinicMessageDTO clinicMessageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ClinicMessage : {}, {}", id, clinicMessageDTO);
        if (clinicMessageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicMessageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicMessageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        clinicMessageDTO = clinicMessageService.update(clinicMessageDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicMessageDTO.getId().toString()))
            .body(clinicMessageDTO);
    }

    /**
     * {@code PATCH  /clinic-messages/:id} : Partial updates given fields of an existing clinicMessage, field will ignore if it is null
     *
     * @param id the id of the clinicMessageDTO to save.
     * @param clinicMessageDTO the clinicMessageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicMessageDTO,
     * or with status {@code 400 (Bad Request)} if the clinicMessageDTO is not valid,
     * or with status {@code 404 (Not Found)} if the clinicMessageDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the clinicMessageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ClinicMessageDTO> partialUpdateClinicMessage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ClinicMessageDTO clinicMessageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ClinicMessage partially : {}, {}", id, clinicMessageDTO);
        if (clinicMessageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicMessageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicMessageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ClinicMessageDTO> result = clinicMessageService.partialUpdate(clinicMessageDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicMessageDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /clinic-messages} : get all the Clinic Messages.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Clinic Messages in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ClinicMessageDTO>> getAllClinicMessages(
        ClinicMessageCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get ClinicMessages by criteria: {}", criteria);

        Page<ClinicMessageDTO> page = clinicMessageQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /clinic-messages/count} : count all the clinicMessages.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countClinicMessages(ClinicMessageCriteria criteria) {
        LOG.debug("REST request to count ClinicMessages by criteria: {}", criteria);
        return ResponseEntity.ok().body(clinicMessageQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /clinic-messages/:id} : get the "id" clinicMessage.
     *
     * @param id the id of the clinicMessageDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the clinicMessageDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClinicMessageDTO> getClinicMessage(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ClinicMessage : {}", id);
        Optional<ClinicMessageDTO> clinicMessageDTO = clinicMessageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(clinicMessageDTO);
    }

    /**
     * {@code DELETE  /clinic-messages/:id} : delete the "id" clinicMessage.
     *
     * @param id the id of the clinicMessageDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClinicMessage(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ClinicMessage : {}", id);
        clinicMessageService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /clinic-messages/_search?query=:query} : search for the clinicMessage corresponding
     * to the query.
     *
     * @param query the query of the clinicMessage search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<ClinicMessageDTO>> searchClinicMessages(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of ClinicMessages for query {}", query);
        try {
            Page<ClinicMessageDTO> page = clinicMessageService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

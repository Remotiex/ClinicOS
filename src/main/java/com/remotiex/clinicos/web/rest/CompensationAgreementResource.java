package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.CompensationAgreementRepository;
import com.remotiex.clinicos.service.CompensationAgreementService;
import com.remotiex.clinicos.service.dto.CompensationAgreementDTO;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.remotiex.clinicos.domain.CompensationAgreement}.
 */
@RestController
@RequestMapping("/api/compensation-agreements")
public class CompensationAgreementResource {

    private static final Logger LOG = LoggerFactory.getLogger(CompensationAgreementResource.class);

    private static final String ENTITY_NAME = "compensationAgreement";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final CompensationAgreementService compensationAgreementService;

    private final CompensationAgreementRepository compensationAgreementRepository;

    public CompensationAgreementResource(
        CompensationAgreementService compensationAgreementService,
        CompensationAgreementRepository compensationAgreementRepository
    ) {
        this.compensationAgreementService = compensationAgreementService;
        this.compensationAgreementRepository = compensationAgreementRepository;
    }

    /**
     * {@code POST  /compensation-agreements} : Create a new compensationAgreement.
     *
     * @param compensationAgreementDTO the compensationAgreementDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new compensationAgreementDTO, or with status {@code 400 (Bad Request)} if the compensationAgreement has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CompensationAgreementDTO> createCompensationAgreement(
        @Valid @RequestBody CompensationAgreementDTO compensationAgreementDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to save CompensationAgreement : {}", compensationAgreementDTO);
        if (compensationAgreementDTO.getId() != null) {
            throw new BadRequestAlertException("A new compensationAgreement cannot already have an ID", ENTITY_NAME, "idexists");
        }
        compensationAgreementDTO = compensationAgreementService.save(compensationAgreementDTO);
        return ResponseEntity.created(new URI("/api/compensation-agreements/" + compensationAgreementDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, compensationAgreementDTO.getId().toString()))
            .body(compensationAgreementDTO);
    }

    /**
     * {@code PUT  /compensation-agreements/:id} : Updates an existing compensationAgreement.
     *
     * @param id the id of the compensationAgreementDTO to save.
     * @param compensationAgreementDTO the compensationAgreementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated compensationAgreementDTO,
     * or with status {@code 400 (Bad Request)} if the compensationAgreementDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the compensationAgreementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CompensationAgreementDTO> updateCompensationAgreement(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CompensationAgreementDTO compensationAgreementDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update CompensationAgreement : {}, {}", id, compensationAgreementDTO);
        if (compensationAgreementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, compensationAgreementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!compensationAgreementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        compensationAgreementDTO = compensationAgreementService.update(compensationAgreementDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, compensationAgreementDTO.getId().toString()))
            .body(compensationAgreementDTO);
    }

    /**
     * {@code PATCH  /compensation-agreements/:id} : Partial updates given fields of an existing compensationAgreement, field will ignore if it is null
     *
     * @param id the id of the compensationAgreementDTO to save.
     * @param compensationAgreementDTO the compensationAgreementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated compensationAgreementDTO,
     * or with status {@code 400 (Bad Request)} if the compensationAgreementDTO is not valid,
     * or with status {@code 404 (Not Found)} if the compensationAgreementDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the compensationAgreementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CompensationAgreementDTO> partialUpdateCompensationAgreement(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CompensationAgreementDTO compensationAgreementDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update CompensationAgreement partially : {}, {}", id, compensationAgreementDTO);
        if (compensationAgreementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, compensationAgreementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!compensationAgreementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CompensationAgreementDTO> result = compensationAgreementService.partialUpdate(compensationAgreementDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, compensationAgreementDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /compensation-agreements} : get all the Compensation Agreements.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Compensation Agreements in body.
     */
    @GetMapping("")
    public List<CompensationAgreementDTO> getAllCompensationAgreements(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all CompensationAgreements");
        return compensationAgreementService.findAll();
    }

    /**
     * {@code GET  /compensation-agreements/:id} : get the "id" compensationAgreement.
     *
     * @param id the id of the compensationAgreementDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the compensationAgreementDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CompensationAgreementDTO> getCompensationAgreement(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CompensationAgreement : {}", id);
        Optional<CompensationAgreementDTO> compensationAgreementDTO = compensationAgreementService.findOne(id);
        return ResponseUtil.wrapOrNotFound(compensationAgreementDTO);
    }

    /**
     * {@code DELETE  /compensation-agreements/:id} : delete the "id" compensationAgreement.
     *
     * @param id the id of the compensationAgreementDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompensationAgreement(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CompensationAgreement : {}", id);
        compensationAgreementService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /compensation-agreements/_search?query=:query} : search for the compensationAgreement corresponding
     * to the query.
     *
     * @param query the query of the compensationAgreement search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<CompensationAgreementDTO> searchCompensationAgreements(@RequestParam("query") String query) {
        LOG.debug("REST request to search CompensationAgreements for query {}", query);
        try {
            return compensationAgreementService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

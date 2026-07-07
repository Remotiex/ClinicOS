package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.PatientAccountRepository;
import com.remotiex.clinicos.service.PatientAccountQueryService;
import com.remotiex.clinicos.service.PatientAccountService;
import com.remotiex.clinicos.service.criteria.PatientAccountCriteria;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.PatientAccount}.
 */
@RestController
@RequestMapping("/api/patient-accounts")
public class PatientAccountResource {

    private static final Logger LOG = LoggerFactory.getLogger(PatientAccountResource.class);

    private static final String ENTITY_NAME = "patientAccount";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final PatientAccountService patientAccountService;

    private final PatientAccountRepository patientAccountRepository;

    private final PatientAccountQueryService patientAccountQueryService;

    public PatientAccountResource(
        PatientAccountService patientAccountService,
        PatientAccountRepository patientAccountRepository,
        PatientAccountQueryService patientAccountQueryService
    ) {
        this.patientAccountService = patientAccountService;
        this.patientAccountRepository = patientAccountRepository;
        this.patientAccountQueryService = patientAccountQueryService;
    }

    /**
     * {@code POST  /patient-accounts} : Create a new patientAccount.
     *
     * @param patientAccountDTO the patientAccountDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new patientAccountDTO, or with status {@code 400 (Bad Request)} if the patientAccount has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PatientAccountDTO> createPatientAccount(@Valid @RequestBody PatientAccountDTO patientAccountDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save PatientAccount : {}", patientAccountDTO);
        if (patientAccountDTO.getId() != null) {
            throw new BadRequestAlertException("A new patientAccount cannot already have an ID", ENTITY_NAME, "idexists");
        }
        patientAccountDTO = patientAccountService.save(patientAccountDTO);
        return ResponseEntity.created(new URI("/api/patient-accounts/" + patientAccountDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, patientAccountDTO.getId().toString()))
            .body(patientAccountDTO);
    }

    /**
     * {@code PUT  /patient-accounts/:id} : Updates an existing patientAccount.
     *
     * @param id the id of the patientAccountDTO to save.
     * @param patientAccountDTO the patientAccountDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated patientAccountDTO,
     * or with status {@code 400 (Bad Request)} if the patientAccountDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the patientAccountDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PatientAccountDTO> updatePatientAccount(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PatientAccountDTO patientAccountDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PatientAccount : {}, {}", id, patientAccountDTO);
        if (patientAccountDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, patientAccountDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!patientAccountRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        patientAccountDTO = patientAccountService.update(patientAccountDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, patientAccountDTO.getId().toString()))
            .body(patientAccountDTO);
    }

    /**
     * {@code PATCH  /patient-accounts/:id} : Partial updates given fields of an existing patientAccount, field will ignore if it is null
     *
     * @param id the id of the patientAccountDTO to save.
     * @param patientAccountDTO the patientAccountDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated patientAccountDTO,
     * or with status {@code 400 (Bad Request)} if the patientAccountDTO is not valid,
     * or with status {@code 404 (Not Found)} if the patientAccountDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the patientAccountDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PatientAccountDTO> partialUpdatePatientAccount(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PatientAccountDTO patientAccountDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PatientAccount partially : {}, {}", id, patientAccountDTO);
        if (patientAccountDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, patientAccountDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!patientAccountRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PatientAccountDTO> result = patientAccountService.partialUpdate(patientAccountDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, patientAccountDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /patient-accounts} : get all the Patient Accounts.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Patient Accounts in body.
     */
    @GetMapping("")
    public ResponseEntity<List<PatientAccountDTO>> getAllPatientAccounts(
        PatientAccountCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get PatientAccounts by criteria: {}", criteria);

        Page<PatientAccountDTO> page = patientAccountQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /patient-accounts/count} : count all the patientAccounts.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countPatientAccounts(PatientAccountCriteria criteria) {
        LOG.debug("REST request to count PatientAccounts by criteria: {}", criteria);
        return ResponseEntity.ok().body(patientAccountQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /patient-accounts/:id} : get the "id" patientAccount.
     *
     * @param id the id of the patientAccountDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the patientAccountDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PatientAccountDTO> getPatientAccount(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PatientAccount : {}", id);
        Optional<PatientAccountDTO> patientAccountDTO = patientAccountService.findOne(id);
        return ResponseUtil.wrapOrNotFound(patientAccountDTO);
    }

    /**
     * {@code DELETE  /patient-accounts/:id} : delete the "id" patientAccount.
     *
     * @param id the id of the patientAccountDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatientAccount(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PatientAccount : {}", id);
        patientAccountService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /patient-accounts/_search?query=:query} : search for the patientAccount corresponding
     * to the query.
     *
     * @param query the query of the patientAccount search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<PatientAccountDTO>> searchPatientAccounts(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of PatientAccounts for query {}", query);
        try {
            Page<PatientAccountDTO> page = patientAccountService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

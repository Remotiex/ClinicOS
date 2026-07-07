package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ClinicPolicyRepository;
import com.remotiex.clinicos.service.ClinicPolicyService;
import com.remotiex.clinicos.service.dto.ClinicPolicyDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ClinicPolicy}.
 */
@RestController
@RequestMapping("/api/clinic-policies")
public class ClinicPolicyResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicPolicyResource.class);

    private static final String ENTITY_NAME = "clinicPolicy";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ClinicPolicyService clinicPolicyService;

    private final ClinicPolicyRepository clinicPolicyRepository;

    public ClinicPolicyResource(ClinicPolicyService clinicPolicyService, ClinicPolicyRepository clinicPolicyRepository) {
        this.clinicPolicyService = clinicPolicyService;
        this.clinicPolicyRepository = clinicPolicyRepository;
    }

    /**
     * {@code POST  /clinic-policies} : Create a new clinicPolicy.
     *
     * @param clinicPolicyDTO the clinicPolicyDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new clinicPolicyDTO, or with status {@code 400 (Bad Request)} if the clinicPolicy has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ClinicPolicyDTO> createClinicPolicy(@Valid @RequestBody ClinicPolicyDTO clinicPolicyDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ClinicPolicy : {}", clinicPolicyDTO);
        if (clinicPolicyDTO.getId() != null) {
            throw new BadRequestAlertException("A new clinicPolicy cannot already have an ID", ENTITY_NAME, "idexists");
        }
        clinicPolicyDTO = clinicPolicyService.save(clinicPolicyDTO);
        return ResponseEntity.created(new URI("/api/clinic-policies/" + clinicPolicyDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, clinicPolicyDTO.getId().toString()))
            .body(clinicPolicyDTO);
    }

    /**
     * {@code PUT  /clinic-policies/:id} : Updates an existing clinicPolicy.
     *
     * @param id the id of the clinicPolicyDTO to save.
     * @param clinicPolicyDTO the clinicPolicyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicPolicyDTO,
     * or with status {@code 400 (Bad Request)} if the clinicPolicyDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the clinicPolicyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClinicPolicyDTO> updateClinicPolicy(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ClinicPolicyDTO clinicPolicyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ClinicPolicy : {}, {}", id, clinicPolicyDTO);
        if (clinicPolicyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicPolicyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicPolicyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        clinicPolicyDTO = clinicPolicyService.update(clinicPolicyDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicPolicyDTO.getId().toString()))
            .body(clinicPolicyDTO);
    }

    /**
     * {@code PATCH  /clinic-policies/:id} : Partial updates given fields of an existing clinicPolicy, field will ignore if it is null
     *
     * @param id the id of the clinicPolicyDTO to save.
     * @param clinicPolicyDTO the clinicPolicyDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicPolicyDTO,
     * or with status {@code 400 (Bad Request)} if the clinicPolicyDTO is not valid,
     * or with status {@code 404 (Not Found)} if the clinicPolicyDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the clinicPolicyDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ClinicPolicyDTO> partialUpdateClinicPolicy(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ClinicPolicyDTO clinicPolicyDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ClinicPolicy partially : {}, {}", id, clinicPolicyDTO);
        if (clinicPolicyDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicPolicyDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicPolicyRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ClinicPolicyDTO> result = clinicPolicyService.partialUpdate(clinicPolicyDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicPolicyDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /clinic-policies} : get all the Clinic Policies.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Clinic Policies in body.
     */
    @GetMapping("")
    public List<ClinicPolicyDTO> getAllClinicPolicies(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ClinicPolicies");
        return clinicPolicyService.findAll();
    }

    /**
     * {@code GET  /clinic-policies/:id} : get the "id" clinicPolicy.
     *
     * @param id the id of the clinicPolicyDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the clinicPolicyDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClinicPolicyDTO> getClinicPolicy(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ClinicPolicy : {}", id);
        Optional<ClinicPolicyDTO> clinicPolicyDTO = clinicPolicyService.findOne(id);
        return ResponseUtil.wrapOrNotFound(clinicPolicyDTO);
    }

    /**
     * {@code DELETE  /clinic-policies/:id} : delete the "id" clinicPolicy.
     *
     * @param id the id of the clinicPolicyDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClinicPolicy(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ClinicPolicy : {}", id);
        clinicPolicyService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /clinic-policies/_search?query=:query} : search for the clinicPolicy corresponding
     * to the query.
     *
     * @param query the query of the clinicPolicy search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<ClinicPolicyDTO> searchClinicPolicies(@RequestParam("query") String query) {
        LOG.debug("REST request to search ClinicPolicies for query {}", query);
        try {
            return clinicPolicyService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

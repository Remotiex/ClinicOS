package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.service.ClinicMemberService;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ClinicMember}.
 */
@RestController
@RequestMapping("/api/clinic-members")
public class ClinicMemberResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClinicMemberResource.class);

    private static final String ENTITY_NAME = "clinicMember";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ClinicMemberService clinicMemberService;

    private final ClinicMemberRepository clinicMemberRepository;

    public ClinicMemberResource(ClinicMemberService clinicMemberService, ClinicMemberRepository clinicMemberRepository) {
        this.clinicMemberService = clinicMemberService;
        this.clinicMemberRepository = clinicMemberRepository;
    }

    /**
     * {@code POST  /clinic-members} : Create a new clinicMember.
     *
     * @param clinicMemberDTO the clinicMemberDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new clinicMemberDTO, or with status {@code 400 (Bad Request)} if the clinicMember has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ClinicMemberDTO> createClinicMember(@Valid @RequestBody ClinicMemberDTO clinicMemberDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ClinicMember : {}", clinicMemberDTO);
        if (clinicMemberDTO.getId() != null) {
            throw new BadRequestAlertException("A new clinicMember cannot already have an ID", ENTITY_NAME, "idexists");
        }
        clinicMemberDTO = clinicMemberService.save(clinicMemberDTO);
        return ResponseEntity.created(new URI("/api/clinic-members/" + clinicMemberDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, clinicMemberDTO.getId().toString()))
            .body(clinicMemberDTO);
    }

    /**
     * {@code PUT  /clinic-members/:id} : Updates an existing clinicMember.
     *
     * @param id the id of the clinicMemberDTO to save.
     * @param clinicMemberDTO the clinicMemberDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicMemberDTO,
     * or with status {@code 400 (Bad Request)} if the clinicMemberDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the clinicMemberDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClinicMemberDTO> updateClinicMember(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ClinicMemberDTO clinicMemberDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ClinicMember : {}, {}", id, clinicMemberDTO);
        if (clinicMemberDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicMemberDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicMemberRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        clinicMemberDTO = clinicMemberService.update(clinicMemberDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicMemberDTO.getId().toString()))
            .body(clinicMemberDTO);
    }

    /**
     * {@code PATCH  /clinic-members/:id} : Partial updates given fields of an existing clinicMember, field will ignore if it is null
     *
     * @param id the id of the clinicMemberDTO to save.
     * @param clinicMemberDTO the clinicMemberDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated clinicMemberDTO,
     * or with status {@code 400 (Bad Request)} if the clinicMemberDTO is not valid,
     * or with status {@code 404 (Not Found)} if the clinicMemberDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the clinicMemberDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ClinicMemberDTO> partialUpdateClinicMember(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ClinicMemberDTO clinicMemberDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ClinicMember partially : {}, {}", id, clinicMemberDTO);
        if (clinicMemberDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinicMemberDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!clinicMemberRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ClinicMemberDTO> result = clinicMemberService.partialUpdate(clinicMemberDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, clinicMemberDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /clinic-members} : get all the Clinic Members.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Clinic Members in body.
     */
    @GetMapping("")
    public List<ClinicMemberDTO> getAllClinicMembers(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ClinicMembers");
        return clinicMemberService.findAll();
    }

    /**
     * {@code GET  /clinic-members/:id} : get the "id" clinicMember.
     *
     * @param id the id of the clinicMemberDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the clinicMemberDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClinicMemberDTO> getClinicMember(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ClinicMember : {}", id);
        Optional<ClinicMemberDTO> clinicMemberDTO = clinicMemberService.findOne(id);
        return ResponseUtil.wrapOrNotFound(clinicMemberDTO);
    }

    /**
     * {@code DELETE  /clinic-members/:id} : delete the "id" clinicMember.
     *
     * @param id the id of the clinicMemberDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClinicMember(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ClinicMember : {}", id);
        clinicMemberService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /clinic-members/_search?query=:query} : search for the clinicMember corresponding
     * to the query.
     *
     * @param query the query of the clinicMember search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<ClinicMemberDTO> searchClinicMembers(@RequestParam("query") String query) {
        LOG.debug("REST request to search ClinicMembers for query {}", query);
        try {
            return clinicMemberService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

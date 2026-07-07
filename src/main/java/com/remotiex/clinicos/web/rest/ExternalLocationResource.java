package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ExternalLocationRepository;
import com.remotiex.clinicos.service.ExternalLocationService;
import com.remotiex.clinicos.service.dto.ExternalLocationDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ExternalLocation}.
 */
@RestController
@RequestMapping("/api/external-locations")
public class ExternalLocationResource {

    private static final Logger LOG = LoggerFactory.getLogger(ExternalLocationResource.class);

    private static final String ENTITY_NAME = "externalLocation";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ExternalLocationService externalLocationService;

    private final ExternalLocationRepository externalLocationRepository;

    public ExternalLocationResource(
        ExternalLocationService externalLocationService,
        ExternalLocationRepository externalLocationRepository
    ) {
        this.externalLocationService = externalLocationService;
        this.externalLocationRepository = externalLocationRepository;
    }

    /**
     * {@code POST  /external-locations} : Create a new externalLocation.
     *
     * @param externalLocationDTO the externalLocationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new externalLocationDTO, or with status {@code 400 (Bad Request)} if the externalLocation has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ExternalLocationDTO> createExternalLocation(@Valid @RequestBody ExternalLocationDTO externalLocationDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ExternalLocation : {}", externalLocationDTO);
        if (externalLocationDTO.getId() != null) {
            throw new BadRequestAlertException("A new externalLocation cannot already have an ID", ENTITY_NAME, "idexists");
        }
        externalLocationDTO = externalLocationService.save(externalLocationDTO);
        return ResponseEntity.created(new URI("/api/external-locations/" + externalLocationDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, externalLocationDTO.getId().toString()))
            .body(externalLocationDTO);
    }

    /**
     * {@code PUT  /external-locations/:id} : Updates an existing externalLocation.
     *
     * @param id the id of the externalLocationDTO to save.
     * @param externalLocationDTO the externalLocationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated externalLocationDTO,
     * or with status {@code 400 (Bad Request)} if the externalLocationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the externalLocationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ExternalLocationDTO> updateExternalLocation(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ExternalLocationDTO externalLocationDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ExternalLocation : {}, {}", id, externalLocationDTO);
        if (externalLocationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, externalLocationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!externalLocationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        externalLocationDTO = externalLocationService.update(externalLocationDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, externalLocationDTO.getId().toString()))
            .body(externalLocationDTO);
    }

    /**
     * {@code PATCH  /external-locations/:id} : Partial updates given fields of an existing externalLocation, field will ignore if it is null
     *
     * @param id the id of the externalLocationDTO to save.
     * @param externalLocationDTO the externalLocationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated externalLocationDTO,
     * or with status {@code 400 (Bad Request)} if the externalLocationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the externalLocationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the externalLocationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ExternalLocationDTO> partialUpdateExternalLocation(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ExternalLocationDTO externalLocationDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ExternalLocation partially : {}, {}", id, externalLocationDTO);
        if (externalLocationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, externalLocationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!externalLocationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ExternalLocationDTO> result = externalLocationService.partialUpdate(externalLocationDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, externalLocationDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /external-locations} : get all the External Locations.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of External Locations in body.
     */
    @GetMapping("")
    public List<ExternalLocationDTO> getAllExternalLocations(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ExternalLocations");
        return externalLocationService.findAll();
    }

    /**
     * {@code GET  /external-locations/:id} : get the "id" externalLocation.
     *
     * @param id the id of the externalLocationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the externalLocationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExternalLocationDTO> getExternalLocation(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ExternalLocation : {}", id);
        Optional<ExternalLocationDTO> externalLocationDTO = externalLocationService.findOne(id);
        return ResponseUtil.wrapOrNotFound(externalLocationDTO);
    }

    /**
     * {@code DELETE  /external-locations/:id} : delete the "id" externalLocation.
     *
     * @param id the id of the externalLocationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExternalLocation(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ExternalLocation : {}", id);
        externalLocationService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /external-locations/_search?query=:query} : search for the externalLocation corresponding
     * to the query.
     *
     * @param query the query of the externalLocation search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<ExternalLocationDTO> searchExternalLocations(@RequestParam("query") String query) {
        LOG.debug("REST request to search ExternalLocations for query {}", query);
        try {
            return externalLocationService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

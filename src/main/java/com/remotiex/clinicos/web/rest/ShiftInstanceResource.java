package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ShiftInstanceRepository;
import com.remotiex.clinicos.service.ShiftInstanceQueryService;
import com.remotiex.clinicos.service.ShiftInstanceService;
import com.remotiex.clinicos.service.criteria.ShiftInstanceCriteria;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ShiftInstance}.
 */
@RestController
@RequestMapping("/api/shift-instances")
public class ShiftInstanceResource {

    private static final Logger LOG = LoggerFactory.getLogger(ShiftInstanceResource.class);

    private static final String ENTITY_NAME = "shiftInstance";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ShiftInstanceService shiftInstanceService;

    private final ShiftInstanceRepository shiftInstanceRepository;

    private final ShiftInstanceQueryService shiftInstanceQueryService;

    public ShiftInstanceResource(
        ShiftInstanceService shiftInstanceService,
        ShiftInstanceRepository shiftInstanceRepository,
        ShiftInstanceQueryService shiftInstanceQueryService
    ) {
        this.shiftInstanceService = shiftInstanceService;
        this.shiftInstanceRepository = shiftInstanceRepository;
        this.shiftInstanceQueryService = shiftInstanceQueryService;
    }

    /**
     * {@code POST  /shift-instances} : Create a new shiftInstance.
     *
     * @param shiftInstanceDTO the shiftInstanceDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new shiftInstanceDTO, or with status {@code 400 (Bad Request)} if the shiftInstance has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ShiftInstanceDTO> createShiftInstance(@Valid @RequestBody ShiftInstanceDTO shiftInstanceDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ShiftInstance : {}", shiftInstanceDTO);
        if (shiftInstanceDTO.getId() != null) {
            throw new BadRequestAlertException("A new shiftInstance cannot already have an ID", ENTITY_NAME, "idexists");
        }
        shiftInstanceDTO = shiftInstanceService.save(shiftInstanceDTO);
        return ResponseEntity.created(new URI("/api/shift-instances/" + shiftInstanceDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, shiftInstanceDTO.getId().toString()))
            .body(shiftInstanceDTO);
    }

    /**
     * {@code PUT  /shift-instances/:id} : Updates an existing shiftInstance.
     *
     * @param id the id of the shiftInstanceDTO to save.
     * @param shiftInstanceDTO the shiftInstanceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shiftInstanceDTO,
     * or with status {@code 400 (Bad Request)} if the shiftInstanceDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the shiftInstanceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ShiftInstanceDTO> updateShiftInstance(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ShiftInstanceDTO shiftInstanceDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ShiftInstance : {}, {}", id, shiftInstanceDTO);
        if (shiftInstanceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shiftInstanceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shiftInstanceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        shiftInstanceDTO = shiftInstanceService.update(shiftInstanceDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shiftInstanceDTO.getId().toString()))
            .body(shiftInstanceDTO);
    }

    /**
     * {@code PATCH  /shift-instances/:id} : Partial updates given fields of an existing shiftInstance, field will ignore if it is null
     *
     * @param id the id of the shiftInstanceDTO to save.
     * @param shiftInstanceDTO the shiftInstanceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shiftInstanceDTO,
     * or with status {@code 400 (Bad Request)} if the shiftInstanceDTO is not valid,
     * or with status {@code 404 (Not Found)} if the shiftInstanceDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the shiftInstanceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ShiftInstanceDTO> partialUpdateShiftInstance(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ShiftInstanceDTO shiftInstanceDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ShiftInstance partially : {}, {}", id, shiftInstanceDTO);
        if (shiftInstanceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shiftInstanceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shiftInstanceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ShiftInstanceDTO> result = shiftInstanceService.partialUpdate(shiftInstanceDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shiftInstanceDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /shift-instances} : get all the Shift Instances.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Shift Instances in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ShiftInstanceDTO>> getAllShiftInstances(ShiftInstanceCriteria criteria) {
        LOG.debug("REST request to get ShiftInstances by criteria: {}", criteria);

        List<ShiftInstanceDTO> entityList = shiftInstanceQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /shift-instances/count} : count all the shiftInstances.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countShiftInstances(ShiftInstanceCriteria criteria) {
        LOG.debug("REST request to count ShiftInstances by criteria: {}", criteria);
        return ResponseEntity.ok().body(shiftInstanceQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /shift-instances/:id} : get the "id" shiftInstance.
     *
     * @param id the id of the shiftInstanceDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the shiftInstanceDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShiftInstanceDTO> getShiftInstance(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ShiftInstance : {}", id);
        Optional<ShiftInstanceDTO> shiftInstanceDTO = shiftInstanceService.findOne(id);
        return ResponseUtil.wrapOrNotFound(shiftInstanceDTO);
    }

    /**
     * {@code DELETE  /shift-instances/:id} : delete the "id" shiftInstance.
     *
     * @param id the id of the shiftInstanceDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShiftInstance(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ShiftInstance : {}", id);
        shiftInstanceService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /shift-instances/_search?query=:query} : search for the shiftInstance corresponding
     * to the query.
     *
     * @param query the query of the shiftInstance search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<ShiftInstanceDTO> searchShiftInstances(@RequestParam("query") String query) {
        LOG.debug("REST request to search ShiftInstances for query {}", query);
        try {
            return shiftInstanceService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

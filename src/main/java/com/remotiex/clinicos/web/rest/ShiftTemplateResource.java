package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.ShiftTemplateRepository;
import com.remotiex.clinicos.service.ShiftTemplateService;
import com.remotiex.clinicos.service.dto.ShiftTemplateDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.ShiftTemplate}.
 */
@RestController
@RequestMapping("/api/shift-templates")
public class ShiftTemplateResource {

    private static final Logger LOG = LoggerFactory.getLogger(ShiftTemplateResource.class);

    private static final String ENTITY_NAME = "shiftTemplate";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final ShiftTemplateService shiftTemplateService;

    private final ShiftTemplateRepository shiftTemplateRepository;

    public ShiftTemplateResource(ShiftTemplateService shiftTemplateService, ShiftTemplateRepository shiftTemplateRepository) {
        this.shiftTemplateService = shiftTemplateService;
        this.shiftTemplateRepository = shiftTemplateRepository;
    }

    /**
     * {@code POST  /shift-templates} : Create a new shiftTemplate.
     *
     * @param shiftTemplateDTO the shiftTemplateDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new shiftTemplateDTO, or with status {@code 400 (Bad Request)} if the shiftTemplate has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ShiftTemplateDTO> createShiftTemplate(@Valid @RequestBody ShiftTemplateDTO shiftTemplateDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ShiftTemplate : {}", shiftTemplateDTO);
        if (shiftTemplateDTO.getId() != null) {
            throw new BadRequestAlertException("A new shiftTemplate cannot already have an ID", ENTITY_NAME, "idexists");
        }
        shiftTemplateDTO = shiftTemplateService.save(shiftTemplateDTO);
        return ResponseEntity.created(new URI("/api/shift-templates/" + shiftTemplateDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, shiftTemplateDTO.getId().toString()))
            .body(shiftTemplateDTO);
    }

    /**
     * {@code PUT  /shift-templates/:id} : Updates an existing shiftTemplate.
     *
     * @param id the id of the shiftTemplateDTO to save.
     * @param shiftTemplateDTO the shiftTemplateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shiftTemplateDTO,
     * or with status {@code 400 (Bad Request)} if the shiftTemplateDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the shiftTemplateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ShiftTemplateDTO> updateShiftTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ShiftTemplateDTO shiftTemplateDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ShiftTemplate : {}, {}", id, shiftTemplateDTO);
        if (shiftTemplateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shiftTemplateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shiftTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        shiftTemplateDTO = shiftTemplateService.update(shiftTemplateDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shiftTemplateDTO.getId().toString()))
            .body(shiftTemplateDTO);
    }

    /**
     * {@code PATCH  /shift-templates/:id} : Partial updates given fields of an existing shiftTemplate, field will ignore if it is null
     *
     * @param id the id of the shiftTemplateDTO to save.
     * @param shiftTemplateDTO the shiftTemplateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shiftTemplateDTO,
     * or with status {@code 400 (Bad Request)} if the shiftTemplateDTO is not valid,
     * or with status {@code 404 (Not Found)} if the shiftTemplateDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the shiftTemplateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ShiftTemplateDTO> partialUpdateShiftTemplate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ShiftTemplateDTO shiftTemplateDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ShiftTemplate partially : {}, {}", id, shiftTemplateDTO);
        if (shiftTemplateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shiftTemplateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!shiftTemplateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ShiftTemplateDTO> result = shiftTemplateService.partialUpdate(shiftTemplateDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, shiftTemplateDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /shift-templates} : get all the Shift Templates.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Shift Templates in body.
     */
    @GetMapping("")
    public List<ShiftTemplateDTO> getAllShiftTemplates(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ShiftTemplates");
        return shiftTemplateService.findAll();
    }

    /**
     * {@code GET  /shift-templates/:id} : get the "id" shiftTemplate.
     *
     * @param id the id of the shiftTemplateDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the shiftTemplateDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShiftTemplateDTO> getShiftTemplate(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ShiftTemplate : {}", id);
        Optional<ShiftTemplateDTO> shiftTemplateDTO = shiftTemplateService.findOne(id);
        return ResponseUtil.wrapOrNotFound(shiftTemplateDTO);
    }

    /**
     * {@code DELETE  /shift-templates/:id} : delete the "id" shiftTemplate.
     *
     * @param id the id of the shiftTemplateDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShiftTemplate(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ShiftTemplate : {}", id);
        shiftTemplateService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /shift-templates/_search?query=:query} : search for the shiftTemplate corresponding
     * to the query.
     *
     * @param query the query of the shiftTemplate search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<ShiftTemplateDTO> searchShiftTemplates(@RequestParam("query") String query) {
        LOG.debug("REST request to search ShiftTemplates for query {}", query);
        try {
            return shiftTemplateService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

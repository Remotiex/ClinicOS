package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.DayCloseRepository;
import com.remotiex.clinicos.service.DayCloseService;
import com.remotiex.clinicos.service.dto.DayCloseDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.DayClose}.
 */
@RestController
@RequestMapping("/api/day-closes")
public class DayCloseResource {

    private static final Logger LOG = LoggerFactory.getLogger(DayCloseResource.class);

    private static final String ENTITY_NAME = "dayClose";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final DayCloseService dayCloseService;

    private final DayCloseRepository dayCloseRepository;

    public DayCloseResource(DayCloseService dayCloseService, DayCloseRepository dayCloseRepository) {
        this.dayCloseService = dayCloseService;
        this.dayCloseRepository = dayCloseRepository;
    }

    /**
     * {@code POST  /day-closes} : Create a new dayClose.
     *
     * @param dayCloseDTO the dayCloseDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new dayCloseDTO, or with status {@code 400 (Bad Request)} if the dayClose has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DayCloseDTO> createDayClose(@Valid @RequestBody DayCloseDTO dayCloseDTO) throws URISyntaxException {
        LOG.debug("REST request to save DayClose : {}", dayCloseDTO);
        if (dayCloseDTO.getId() != null) {
            throw new BadRequestAlertException("A new dayClose cannot already have an ID", ENTITY_NAME, "idexists");
        }
        dayCloseDTO = dayCloseService.save(dayCloseDTO);
        return ResponseEntity.created(new URI("/api/day-closes/" + dayCloseDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dayCloseDTO.getId().toString()))
            .body(dayCloseDTO);
    }

    /**
     * {@code PUT  /day-closes/:id} : Updates an existing dayClose.
     *
     * @param id the id of the dayCloseDTO to save.
     * @param dayCloseDTO the dayCloseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dayCloseDTO,
     * or with status {@code 400 (Bad Request)} if the dayCloseDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the dayCloseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DayCloseDTO> updateDayClose(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DayCloseDTO dayCloseDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DayClose : {}, {}", id, dayCloseDTO);
        if (dayCloseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dayCloseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dayCloseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        dayCloseDTO = dayCloseService.update(dayCloseDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dayCloseDTO.getId().toString()))
            .body(dayCloseDTO);
    }

    /**
     * {@code PATCH  /day-closes/:id} : Partial updates given fields of an existing dayClose, field will ignore if it is null
     *
     * @param id the id of the dayCloseDTO to save.
     * @param dayCloseDTO the dayCloseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dayCloseDTO,
     * or with status {@code 400 (Bad Request)} if the dayCloseDTO is not valid,
     * or with status {@code 404 (Not Found)} if the dayCloseDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the dayCloseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DayCloseDTO> partialUpdateDayClose(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DayCloseDTO dayCloseDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DayClose partially : {}, {}", id, dayCloseDTO);
        if (dayCloseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dayCloseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dayCloseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DayCloseDTO> result = dayCloseService.partialUpdate(dayCloseDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dayCloseDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /day-closes} : get all the Day Closes.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Day Closes in body.
     */
    @GetMapping("")
    public List<DayCloseDTO> getAllDayCloses(@RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload) {
        LOG.debug("REST request to get all DayCloses");
        return dayCloseService.findAll();
    }

    /**
     * {@code GET  /day-closes/:id} : get the "id" dayClose.
     *
     * @param id the id of the dayCloseDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the dayCloseDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DayCloseDTO> getDayClose(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DayClose : {}", id);
        Optional<DayCloseDTO> dayCloseDTO = dayCloseService.findOne(id);
        return ResponseUtil.wrapOrNotFound(dayCloseDTO);
    }

    /**
     * {@code DELETE  /day-closes/:id} : delete the "id" dayClose.
     *
     * @param id the id of the dayCloseDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDayClose(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DayClose : {}", id);
        dayCloseService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /day-closes/_search?query=:query} : search for the dayClose corresponding
     * to the query.
     *
     * @param query the query of the dayClose search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<DayCloseDTO> searchDayCloses(@RequestParam("query") String query) {
        LOG.debug("REST request to search DayCloses for query {}", query);
        try {
            return dayCloseService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

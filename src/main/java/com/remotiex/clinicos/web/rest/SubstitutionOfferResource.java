package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.SubstitutionOfferRepository;
import com.remotiex.clinicos.service.SubstitutionOfferService;
import com.remotiex.clinicos.service.dto.SubstitutionOfferDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.SubstitutionOffer}.
 */
@RestController
@RequestMapping("/api/substitution-offers")
public class SubstitutionOfferResource {

    private static final Logger LOG = LoggerFactory.getLogger(SubstitutionOfferResource.class);

    private static final String ENTITY_NAME = "substitutionOffer";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final SubstitutionOfferService substitutionOfferService;

    private final SubstitutionOfferRepository substitutionOfferRepository;

    public SubstitutionOfferResource(
        SubstitutionOfferService substitutionOfferService,
        SubstitutionOfferRepository substitutionOfferRepository
    ) {
        this.substitutionOfferService = substitutionOfferService;
        this.substitutionOfferRepository = substitutionOfferRepository;
    }

    /**
     * {@code POST  /substitution-offers} : Create a new substitutionOffer.
     *
     * @param substitutionOfferDTO the substitutionOfferDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new substitutionOfferDTO, or with status {@code 400 (Bad Request)} if the substitutionOffer has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SubstitutionOfferDTO> createSubstitutionOffer(@Valid @RequestBody SubstitutionOfferDTO substitutionOfferDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save SubstitutionOffer : {}", substitutionOfferDTO);
        if (substitutionOfferDTO.getId() != null) {
            throw new BadRequestAlertException("A new substitutionOffer cannot already have an ID", ENTITY_NAME, "idexists");
        }
        substitutionOfferDTO = substitutionOfferService.save(substitutionOfferDTO);
        return ResponseEntity.created(new URI("/api/substitution-offers/" + substitutionOfferDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, substitutionOfferDTO.getId().toString()))
            .body(substitutionOfferDTO);
    }

    /**
     * {@code PUT  /substitution-offers/:id} : Updates an existing substitutionOffer.
     *
     * @param id the id of the substitutionOfferDTO to save.
     * @param substitutionOfferDTO the substitutionOfferDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated substitutionOfferDTO,
     * or with status {@code 400 (Bad Request)} if the substitutionOfferDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the substitutionOfferDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstitutionOfferDTO> updateSubstitutionOffer(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SubstitutionOfferDTO substitutionOfferDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SubstitutionOffer : {}, {}", id, substitutionOfferDTO);
        if (substitutionOfferDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, substitutionOfferDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!substitutionOfferRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        substitutionOfferDTO = substitutionOfferService.update(substitutionOfferDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, substitutionOfferDTO.getId().toString()))
            .body(substitutionOfferDTO);
    }

    /**
     * {@code PATCH  /substitution-offers/:id} : Partial updates given fields of an existing substitutionOffer, field will ignore if it is null
     *
     * @param id the id of the substitutionOfferDTO to save.
     * @param substitutionOfferDTO the substitutionOfferDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated substitutionOfferDTO,
     * or with status {@code 400 (Bad Request)} if the substitutionOfferDTO is not valid,
     * or with status {@code 404 (Not Found)} if the substitutionOfferDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the substitutionOfferDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SubstitutionOfferDTO> partialUpdateSubstitutionOffer(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SubstitutionOfferDTO substitutionOfferDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SubstitutionOffer partially : {}, {}", id, substitutionOfferDTO);
        if (substitutionOfferDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, substitutionOfferDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!substitutionOfferRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SubstitutionOfferDTO> result = substitutionOfferService.partialUpdate(substitutionOfferDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, substitutionOfferDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /substitution-offers} : get all the Substitution Offers.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Substitution Offers in body.
     */
    @GetMapping("")
    public List<SubstitutionOfferDTO> getAllSubstitutionOffers() {
        LOG.debug("REST request to get all SubstitutionOffers");
        return substitutionOfferService.findAll();
    }

    /**
     * {@code GET  /substitution-offers/:id} : get the "id" substitutionOffer.
     *
     * @param id the id of the substitutionOfferDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the substitutionOfferDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstitutionOfferDTO> getSubstitutionOffer(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SubstitutionOffer : {}", id);
        Optional<SubstitutionOfferDTO> substitutionOfferDTO = substitutionOfferService.findOne(id);
        return ResponseUtil.wrapOrNotFound(substitutionOfferDTO);
    }

    /**
     * {@code DELETE  /substitution-offers/:id} : delete the "id" substitutionOffer.
     *
     * @param id the id of the substitutionOfferDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubstitutionOffer(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SubstitutionOffer : {}", id);
        substitutionOfferService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /substitution-offers/_search?query=:query} : search for the substitutionOffer corresponding
     * to the query.
     *
     * @param query the query of the substitutionOffer search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<SubstitutionOfferDTO> searchSubstitutionOffers(@RequestParam("query") String query) {
        LOG.debug("REST request to search SubstitutionOffers for query {}", query);
        try {
            return substitutionOfferService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

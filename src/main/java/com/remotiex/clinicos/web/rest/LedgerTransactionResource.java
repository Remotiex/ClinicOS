package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.LedgerTransactionRepository;
import com.remotiex.clinicos.service.LedgerTransactionQueryService;
import com.remotiex.clinicos.service.LedgerTransactionService;
import com.remotiex.clinicos.service.criteria.LedgerTransactionCriteria;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.LedgerTransaction}.
 */
@RestController
@RequestMapping("/api/ledger-transactions")
public class LedgerTransactionResource {

    private static final Logger LOG = LoggerFactory.getLogger(LedgerTransactionResource.class);

    private static final String ENTITY_NAME = "ledgerTransaction";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final LedgerTransactionService ledgerTransactionService;

    private final LedgerTransactionRepository ledgerTransactionRepository;

    private final LedgerTransactionQueryService ledgerTransactionQueryService;

    public LedgerTransactionResource(
        LedgerTransactionService ledgerTransactionService,
        LedgerTransactionRepository ledgerTransactionRepository,
        LedgerTransactionQueryService ledgerTransactionQueryService
    ) {
        this.ledgerTransactionService = ledgerTransactionService;
        this.ledgerTransactionRepository = ledgerTransactionRepository;
        this.ledgerTransactionQueryService = ledgerTransactionQueryService;
    }

    /**
     * {@code POST  /ledger-transactions} : Create a new ledgerTransaction.
     *
     * @param ledgerTransactionDTO the ledgerTransactionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new ledgerTransactionDTO, or with status {@code 400 (Bad Request)} if the ledgerTransaction has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<LedgerTransactionDTO> createLedgerTransaction(@Valid @RequestBody LedgerTransactionDTO ledgerTransactionDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save LedgerTransaction : {}", ledgerTransactionDTO);
        if (ledgerTransactionDTO.getId() != null) {
            throw new BadRequestAlertException("A new ledgerTransaction cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ledgerTransactionDTO = ledgerTransactionService.save(ledgerTransactionDTO);
        return ResponseEntity.created(new URI("/api/ledger-transactions/" + ledgerTransactionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, ledgerTransactionDTO.getId().toString()))
            .body(ledgerTransactionDTO);
    }

    /**
     * {@code PUT  /ledger-transactions/:id} : Updates an existing ledgerTransaction.
     *
     * @param id the id of the ledgerTransactionDTO to save.
     * @param ledgerTransactionDTO the ledgerTransactionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ledgerTransactionDTO,
     * or with status {@code 400 (Bad Request)} if the ledgerTransactionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the ledgerTransactionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<LedgerTransactionDTO> updateLedgerTransaction(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody LedgerTransactionDTO ledgerTransactionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update LedgerTransaction : {}, {}", id, ledgerTransactionDTO);
        if (ledgerTransactionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ledgerTransactionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ledgerTransactionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ledgerTransactionDTO = ledgerTransactionService.update(ledgerTransactionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ledgerTransactionDTO.getId().toString()))
            .body(ledgerTransactionDTO);
    }

    /**
     * {@code PATCH  /ledger-transactions/:id} : Partial updates given fields of an existing ledgerTransaction, field will ignore if it is null
     *
     * @param id the id of the ledgerTransactionDTO to save.
     * @param ledgerTransactionDTO the ledgerTransactionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated ledgerTransactionDTO,
     * or with status {@code 400 (Bad Request)} if the ledgerTransactionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the ledgerTransactionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the ledgerTransactionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<LedgerTransactionDTO> partialUpdateLedgerTransaction(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody LedgerTransactionDTO ledgerTransactionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update LedgerTransaction partially : {}, {}", id, ledgerTransactionDTO);
        if (ledgerTransactionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, ledgerTransactionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!ledgerTransactionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LedgerTransactionDTO> result = ledgerTransactionService.partialUpdate(ledgerTransactionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, ledgerTransactionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /ledger-transactions} : get all the Ledger Transactions.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Ledger Transactions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<LedgerTransactionDTO>> getAllLedgerTransactions(
        LedgerTransactionCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get LedgerTransactions by criteria: {}", criteria);

        Page<LedgerTransactionDTO> page = ledgerTransactionQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /ledger-transactions/count} : count all the ledgerTransactions.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countLedgerTransactions(LedgerTransactionCriteria criteria) {
        LOG.debug("REST request to count LedgerTransactions by criteria: {}", criteria);
        return ResponseEntity.ok().body(ledgerTransactionQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /ledger-transactions/:id} : get the "id" ledgerTransaction.
     *
     * @param id the id of the ledgerTransactionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the ledgerTransactionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LedgerTransactionDTO> getLedgerTransaction(@PathVariable("id") Long id) {
        LOG.debug("REST request to get LedgerTransaction : {}", id);
        Optional<LedgerTransactionDTO> ledgerTransactionDTO = ledgerTransactionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(ledgerTransactionDTO);
    }

    /**
     * {@code DELETE  /ledger-transactions/:id} : delete the "id" ledgerTransaction.
     *
     * @param id the id of the ledgerTransactionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLedgerTransaction(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete LedgerTransaction : {}", id);
        ledgerTransactionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /ledger-transactions/_search?query=:query} : search for the ledgerTransaction corresponding
     * to the query.
     *
     * @param query the query of the ledgerTransaction search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<LedgerTransactionDTO>> searchLedgerTransactions(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of LedgerTransactions for query {}", query);
        try {
            Page<LedgerTransactionDTO> page = ledgerTransactionService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

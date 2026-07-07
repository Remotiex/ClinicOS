package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.BookingLineRepository;
import com.remotiex.clinicos.service.BookingLineService;
import com.remotiex.clinicos.service.dto.BookingLineDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.BookingLine}.
 */
@RestController
@RequestMapping("/api/booking-lines")
public class BookingLineResource {

    private static final Logger LOG = LoggerFactory.getLogger(BookingLineResource.class);

    private static final String ENTITY_NAME = "bookingLine";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final BookingLineService bookingLineService;

    private final BookingLineRepository bookingLineRepository;

    public BookingLineResource(BookingLineService bookingLineService, BookingLineRepository bookingLineRepository) {
        this.bookingLineService = bookingLineService;
        this.bookingLineRepository = bookingLineRepository;
    }

    /**
     * {@code POST  /booking-lines} : Create a new bookingLine.
     *
     * @param bookingLineDTO the bookingLineDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new bookingLineDTO, or with status {@code 400 (Bad Request)} if the bookingLine has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<BookingLineDTO> createBookingLine(@Valid @RequestBody BookingLineDTO bookingLineDTO) throws URISyntaxException {
        LOG.debug("REST request to save BookingLine : {}", bookingLineDTO);
        if (bookingLineDTO.getId() != null) {
            throw new BadRequestAlertException("A new bookingLine cannot already have an ID", ENTITY_NAME, "idexists");
        }
        bookingLineDTO = bookingLineService.save(bookingLineDTO);
        return ResponseEntity.created(new URI("/api/booking-lines/" + bookingLineDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, bookingLineDTO.getId().toString()))
            .body(bookingLineDTO);
    }

    /**
     * {@code PUT  /booking-lines/:id} : Updates an existing bookingLine.
     *
     * @param id the id of the bookingLineDTO to save.
     * @param bookingLineDTO the bookingLineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bookingLineDTO,
     * or with status {@code 400 (Bad Request)} if the bookingLineDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the bookingLineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BookingLineDTO> updateBookingLine(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody BookingLineDTO bookingLineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update BookingLine : {}, {}", id, bookingLineDTO);
        if (bookingLineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bookingLineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bookingLineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        bookingLineDTO = bookingLineService.update(bookingLineDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bookingLineDTO.getId().toString()))
            .body(bookingLineDTO);
    }

    /**
     * {@code PATCH  /booking-lines/:id} : Partial updates given fields of an existing bookingLine, field will ignore if it is null
     *
     * @param id the id of the bookingLineDTO to save.
     * @param bookingLineDTO the bookingLineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bookingLineDTO,
     * or with status {@code 400 (Bad Request)} if the bookingLineDTO is not valid,
     * or with status {@code 404 (Not Found)} if the bookingLineDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the bookingLineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<BookingLineDTO> partialUpdateBookingLine(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody BookingLineDTO bookingLineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update BookingLine partially : {}, {}", id, bookingLineDTO);
        if (bookingLineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bookingLineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bookingLineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<BookingLineDTO> result = bookingLineService.partialUpdate(bookingLineDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bookingLineDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /booking-lines} : get all the Booking Lines.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Booking Lines in body.
     */
    @GetMapping("")
    public ResponseEntity<List<BookingLineDTO>> getAllBookingLines(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of BookingLines");
        Page<BookingLineDTO> page = bookingLineService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /booking-lines/:id} : get the "id" bookingLine.
     *
     * @param id the id of the bookingLineDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the bookingLineDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingLineDTO> getBookingLine(@PathVariable("id") Long id) {
        LOG.debug("REST request to get BookingLine : {}", id);
        Optional<BookingLineDTO> bookingLineDTO = bookingLineService.findOne(id);
        return ResponseUtil.wrapOrNotFound(bookingLineDTO);
    }

    /**
     * {@code DELETE  /booking-lines/:id} : delete the "id" bookingLine.
     *
     * @param id the id of the bookingLineDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookingLine(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete BookingLine : {}", id);
        bookingLineService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /booking-lines/_search?query=:query} : search for the bookingLine corresponding
     * to the query.
     *
     * @param query the query of the bookingLine search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<BookingLineDTO>> searchBookingLines(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of BookingLines for query {}", query);
        try {
            Page<BookingLineDTO> page = bookingLineService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

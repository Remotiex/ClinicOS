package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.BookingEventRepository;
import com.remotiex.clinicos.service.BookingEventService;
import com.remotiex.clinicos.service.dto.BookingEventDTO;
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
 * REST controller for managing {@link com.remotiex.clinicos.domain.BookingEvent}.
 */
@RestController
@RequestMapping("/api/booking-events")
public class BookingEventResource {

    private static final Logger LOG = LoggerFactory.getLogger(BookingEventResource.class);

    private static final String ENTITY_NAME = "bookingEvent";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final BookingEventService bookingEventService;

    private final BookingEventRepository bookingEventRepository;

    public BookingEventResource(BookingEventService bookingEventService, BookingEventRepository bookingEventRepository) {
        this.bookingEventService = bookingEventService;
        this.bookingEventRepository = bookingEventRepository;
    }

    /**
     * {@code POST  /booking-events} : Create a new bookingEvent.
     *
     * @param bookingEventDTO the bookingEventDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new bookingEventDTO, or with status {@code 400 (Bad Request)} if the bookingEvent has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<BookingEventDTO> createBookingEvent(@Valid @RequestBody BookingEventDTO bookingEventDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save BookingEvent : {}", bookingEventDTO);
        if (bookingEventDTO.getId() != null) {
            throw new BadRequestAlertException("A new bookingEvent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        bookingEventDTO = bookingEventService.save(bookingEventDTO);
        return ResponseEntity.created(new URI("/api/booking-events/" + bookingEventDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, bookingEventDTO.getId().toString()))
            .body(bookingEventDTO);
    }

    /**
     * {@code PUT  /booking-events/:id} : Updates an existing bookingEvent.
     *
     * @param id the id of the bookingEventDTO to save.
     * @param bookingEventDTO the bookingEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bookingEventDTO,
     * or with status {@code 400 (Bad Request)} if the bookingEventDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the bookingEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BookingEventDTO> updateBookingEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody BookingEventDTO bookingEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update BookingEvent : {}, {}", id, bookingEventDTO);
        if (bookingEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bookingEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bookingEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        bookingEventDTO = bookingEventService.update(bookingEventDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bookingEventDTO.getId().toString()))
            .body(bookingEventDTO);
    }

    /**
     * {@code PATCH  /booking-events/:id} : Partial updates given fields of an existing bookingEvent, field will ignore if it is null
     *
     * @param id the id of the bookingEventDTO to save.
     * @param bookingEventDTO the bookingEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bookingEventDTO,
     * or with status {@code 400 (Bad Request)} if the bookingEventDTO is not valid,
     * or with status {@code 404 (Not Found)} if the bookingEventDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the bookingEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<BookingEventDTO> partialUpdateBookingEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody BookingEventDTO bookingEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update BookingEvent partially : {}, {}", id, bookingEventDTO);
        if (bookingEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bookingEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bookingEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<BookingEventDTO> result = bookingEventService.partialUpdate(bookingEventDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bookingEventDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /booking-events} : get all the Booking Events.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Booking Events in body.
     */
    @GetMapping("")
    public ResponseEntity<List<BookingEventDTO>> getAllBookingEvents(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of BookingEvents");
        Page<BookingEventDTO> page = bookingEventService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /booking-events/:id} : get the "id" bookingEvent.
     *
     * @param id the id of the bookingEventDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the bookingEventDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingEventDTO> getBookingEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to get BookingEvent : {}", id);
        Optional<BookingEventDTO> bookingEventDTO = bookingEventService.findOne(id);
        return ResponseUtil.wrapOrNotFound(bookingEventDTO);
    }

    /**
     * {@code DELETE  /booking-events/:id} : delete the "id" bookingEvent.
     *
     * @param id the id of the bookingEventDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookingEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete BookingEvent : {}", id);
        bookingEventService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /booking-events/_search?query=:query} : search for the bookingEvent corresponding
     * to the query.
     *
     * @param query the query of the bookingEvent search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<BookingEventDTO>> searchBookingEvents(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of BookingEvents for query {}", query);
        try {
            Page<BookingEventDTO> page = bookingEventService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

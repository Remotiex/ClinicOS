package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.BookingEvent;
import com.remotiex.clinicos.repository.BookingEventRepository;
import com.remotiex.clinicos.repository.search.BookingEventSearchRepository;
import com.remotiex.clinicos.service.dto.BookingEventDTO;
import com.remotiex.clinicos.service.mapper.BookingEventMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.BookingEvent}.
 */
@Service
@Transactional
public class BookingEventService {

    private static final Logger LOG = LoggerFactory.getLogger(BookingEventService.class);

    private final BookingEventRepository bookingEventRepository;

    private final BookingEventMapper bookingEventMapper;

    private final BookingEventSearchRepository bookingEventSearchRepository;

    public BookingEventService(
        BookingEventRepository bookingEventRepository,
        BookingEventMapper bookingEventMapper,
        BookingEventSearchRepository bookingEventSearchRepository
    ) {
        this.bookingEventRepository = bookingEventRepository;
        this.bookingEventMapper = bookingEventMapper;
        this.bookingEventSearchRepository = bookingEventSearchRepository;
    }

    /**
     * Save a bookingEvent.
     *
     * @param bookingEventDTO the entity to save.
     * @return the persisted entity.
     */
    public BookingEventDTO save(BookingEventDTO bookingEventDTO) {
        LOG.debug("Request to save BookingEvent : {}", bookingEventDTO);
        BookingEvent bookingEvent = bookingEventMapper.toEntity(bookingEventDTO);
        bookingEvent = bookingEventRepository.save(bookingEvent);
        bookingEventSearchRepository.index(bookingEvent);
        return bookingEventMapper.toDto(bookingEvent);
    }

    /**
     * Update a bookingEvent.
     *
     * @param bookingEventDTO the entity to save.
     * @return the persisted entity.
     */
    public BookingEventDTO update(BookingEventDTO bookingEventDTO) {
        LOG.debug("Request to update BookingEvent : {}", bookingEventDTO);
        BookingEvent bookingEvent = bookingEventMapper.toEntity(bookingEventDTO);
        bookingEvent = bookingEventRepository.save(bookingEvent);
        bookingEventSearchRepository.index(bookingEvent);
        return bookingEventMapper.toDto(bookingEvent);
    }

    /**
     * Partially update a bookingEvent.
     *
     * @param bookingEventDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BookingEventDTO> partialUpdate(BookingEventDTO bookingEventDTO) {
        LOG.debug("Request to partially update BookingEvent : {}", bookingEventDTO);

        return bookingEventRepository
            .findById(bookingEventDTO.getId())
            .map(existingBookingEvent -> {
                bookingEventMapper.partialUpdate(existingBookingEvent, bookingEventDTO);

                return existingBookingEvent;
            })
            .map(bookingEventRepository::save)
            .map(savedBookingEvent -> {
                bookingEventSearchRepository.index(savedBookingEvent);
                return savedBookingEvent;
            })
            .map(bookingEventMapper::toDto);
    }

    /**
     * Get all the bookingEvents.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingEventDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all BookingEvents");
        return bookingEventRepository.findAll(pageable).map(bookingEventMapper::toDto);
    }

    /**
     * Get one bookingEvent by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BookingEventDTO> findOne(Long id) {
        LOG.debug("Request to get BookingEvent : {}", id);
        return bookingEventRepository.findById(id).map(bookingEventMapper::toDto);
    }

    /**
     * Delete the bookingEvent by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete BookingEvent : {}", id);
        bookingEventRepository.deleteById(id);
        bookingEventSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the bookingEvent corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingEventDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of BookingEvents for query {}", query);
        return bookingEventSearchRepository.search(query, pageable).map(bookingEventMapper::toDto);
    }
}

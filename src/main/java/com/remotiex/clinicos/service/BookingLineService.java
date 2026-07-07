package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.repository.BookingLineRepository;
import com.remotiex.clinicos.repository.search.BookingLineSearchRepository;
import com.remotiex.clinicos.service.dto.BookingLineDTO;
import com.remotiex.clinicos.service.mapper.BookingLineMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.BookingLine}.
 */
@Service
@Transactional
public class BookingLineService {

    private static final Logger LOG = LoggerFactory.getLogger(BookingLineService.class);

    private final BookingLineRepository bookingLineRepository;

    private final BookingLineMapper bookingLineMapper;

    private final BookingLineSearchRepository bookingLineSearchRepository;

    public BookingLineService(
        BookingLineRepository bookingLineRepository,
        BookingLineMapper bookingLineMapper,
        BookingLineSearchRepository bookingLineSearchRepository
    ) {
        this.bookingLineRepository = bookingLineRepository;
        this.bookingLineMapper = bookingLineMapper;
        this.bookingLineSearchRepository = bookingLineSearchRepository;
    }

    /**
     * Save a bookingLine.
     *
     * @param bookingLineDTO the entity to save.
     * @return the persisted entity.
     */
    public BookingLineDTO save(BookingLineDTO bookingLineDTO) {
        LOG.debug("Request to save BookingLine : {}", bookingLineDTO);
        BookingLine bookingLine = bookingLineMapper.toEntity(bookingLineDTO);
        bookingLine = bookingLineRepository.save(bookingLine);
        bookingLineSearchRepository.index(bookingLine);
        return bookingLineMapper.toDto(bookingLine);
    }

    /**
     * Update a bookingLine.
     *
     * @param bookingLineDTO the entity to save.
     * @return the persisted entity.
     */
    public BookingLineDTO update(BookingLineDTO bookingLineDTO) {
        LOG.debug("Request to update BookingLine : {}", bookingLineDTO);
        BookingLine bookingLine = bookingLineMapper.toEntity(bookingLineDTO);
        bookingLine = bookingLineRepository.save(bookingLine);
        bookingLineSearchRepository.index(bookingLine);
        return bookingLineMapper.toDto(bookingLine);
    }

    /**
     * Partially update a bookingLine.
     *
     * @param bookingLineDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BookingLineDTO> partialUpdate(BookingLineDTO bookingLineDTO) {
        LOG.debug("Request to partially update BookingLine : {}", bookingLineDTO);

        return bookingLineRepository
            .findById(bookingLineDTO.getId())
            .map(existingBookingLine -> {
                bookingLineMapper.partialUpdate(existingBookingLine, bookingLineDTO);

                return existingBookingLine;
            })
            .map(bookingLineRepository::save)
            .map(savedBookingLine -> {
                bookingLineSearchRepository.index(savedBookingLine);
                return savedBookingLine;
            })
            .map(bookingLineMapper::toDto);
    }

    /**
     * Get all the bookingLines.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingLineDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all BookingLines");
        return bookingLineRepository.findAll(pageable).map(bookingLineMapper::toDto);
    }

    /**
     * Get one bookingLine by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BookingLineDTO> findOne(Long id) {
        LOG.debug("Request to get BookingLine : {}", id);
        return bookingLineRepository.findById(id).map(bookingLineMapper::toDto);
    }

    /**
     * Delete the bookingLine by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete BookingLine : {}", id);
        bookingLineRepository.deleteById(id);
        bookingLineSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the bookingLine corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingLineDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of BookingLines for query {}", query);
        return bookingLineSearchRepository.search(query, pageable).map(bookingLineMapper::toDto);
    }
}

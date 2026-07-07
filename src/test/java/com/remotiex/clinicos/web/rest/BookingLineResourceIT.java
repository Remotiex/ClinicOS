package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.BookingLineAsserts.*;
import static com.remotiex.clinicos.web.rest.TestUtil.createUpdateProxyForBean;
import static com.remotiex.clinicos.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.repository.BookingLineRepository;
import com.remotiex.clinicos.repository.search.BookingLineSearchRepository;
import com.remotiex.clinicos.service.dto.BookingLineDTO;
import com.remotiex.clinicos.service.mapper.BookingLineMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link BookingLineResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class BookingLineResourceIT {

    private static final BigDecimal DEFAULT_PRICE_AT_TIME = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_AT_TIME = new BigDecimal(1);

    private static final BigDecimal DEFAULT_DISCOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT = new BigDecimal(1);

    private static final String DEFAULT_DISCOUNT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_DISCOUNT_REASON = "BBBBBBBBBB";

    private static final UUID DEFAULT_CLIENT_ID = UUID.randomUUID();
    private static final UUID UPDATED_CLIENT_ID = UUID.randomUUID();

    private static final String ENTITY_API_URL = "/api/booking-lines";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/booking-lines/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BookingLineRepository bookingLineRepository;

    @Autowired
    private BookingLineMapper bookingLineMapper;

    @Autowired
    private BookingLineSearchRepository bookingLineSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBookingLineMockMvc;

    private BookingLine bookingLine;

    private BookingLine insertedBookingLine;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BookingLine createEntity(EntityManager em) {
        BookingLine bookingLine = new BookingLine()
            .priceAtTime(DEFAULT_PRICE_AT_TIME)
            .discount(DEFAULT_DISCOUNT)
            .discountReason(DEFAULT_DISCOUNT_REASON)
            .clientId(DEFAULT_CLIENT_ID);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        bookingLine.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        bookingLine.setBooking(booking);
        // Add required entity
        ServiceItem serviceItem;
        if (TestUtil.findAll(em, ServiceItem.class).isEmpty()) {
            serviceItem = ServiceItemResourceIT.createEntity(em);
            em.persist(serviceItem);
            em.flush();
        } else {
            serviceItem = TestUtil.findAll(em, ServiceItem.class).get(0);
        }
        bookingLine.setServiceItem(serviceItem);
        return bookingLine;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BookingLine createUpdatedEntity(EntityManager em) {
        BookingLine updatedBookingLine = new BookingLine()
            .priceAtTime(UPDATED_PRICE_AT_TIME)
            .discount(UPDATED_DISCOUNT)
            .discountReason(UPDATED_DISCOUNT_REASON)
            .clientId(UPDATED_CLIENT_ID);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedBookingLine.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createUpdatedEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        updatedBookingLine.setBooking(booking);
        // Add required entity
        ServiceItem serviceItem;
        if (TestUtil.findAll(em, ServiceItem.class).isEmpty()) {
            serviceItem = ServiceItemResourceIT.createUpdatedEntity(em);
            em.persist(serviceItem);
            em.flush();
        } else {
            serviceItem = TestUtil.findAll(em, ServiceItem.class).get(0);
        }
        updatedBookingLine.setServiceItem(serviceItem);
        return updatedBookingLine;
    }

    @BeforeEach
    void initTest() {
        bookingLine = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedBookingLine != null) {
            bookingLineRepository.delete(insertedBookingLine);
            bookingLineSearchRepository.delete(insertedBookingLine);
            insertedBookingLine = null;
        }
    }

    @Test
    @Transactional
    void createBookingLine() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);
        var returnedBookingLineDTO = om.readValue(
            restBookingLineMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingLineDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BookingLineDTO.class
        );

        // Validate the BookingLine in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBookingLine = bookingLineMapper.toEntity(returnedBookingLineDTO);
        assertBookingLineUpdatableFieldsEquals(returnedBookingLine, getPersistedBookingLine(returnedBookingLine));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedBookingLine = returnedBookingLine;
    }

    @Test
    @Transactional
    void createBookingLineWithExistingId() throws Exception {
        // Create the BookingLine with an existing ID
        bookingLine.setId(1L);
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restBookingLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingLineDTO)))
            .andExpect(status().isBadRequest());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriceAtTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        // set the field null
        bookingLine.setPriceAtTime(null);

        // Create the BookingLine, which fails.
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        restBookingLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingLineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllBookingLines() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);

        // Get all the bookingLineList
        restBookingLineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bookingLine.getId().intValue())))
            .andExpect(jsonPath("$.[*].priceAtTime").value(hasItem(sameNumber(DEFAULT_PRICE_AT_TIME))))
            .andExpect(jsonPath("$.[*].discount").value(hasItem(sameNumber(DEFAULT_DISCOUNT))))
            .andExpect(jsonPath("$.[*].discountReason").value(hasItem(DEFAULT_DISCOUNT_REASON)))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    @Test
    @Transactional
    void getBookingLine() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);

        // Get the bookingLine
        restBookingLineMockMvc
            .perform(get(ENTITY_API_URL_ID, bookingLine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(bookingLine.getId().intValue()))
            .andExpect(jsonPath("$.priceAtTime").value(sameNumber(DEFAULT_PRICE_AT_TIME)))
            .andExpect(jsonPath("$.discount").value(sameNumber(DEFAULT_DISCOUNT)))
            .andExpect(jsonPath("$.discountReason").value(DEFAULT_DISCOUNT_REASON))
            .andExpect(jsonPath("$.clientId").value(DEFAULT_CLIENT_ID.toString()));
    }

    @Test
    @Transactional
    void getNonExistingBookingLine() throws Exception {
        // Get the bookingLine
        restBookingLineMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBookingLine() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        bookingLineSearchRepository.save(bookingLine);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());

        // Update the bookingLine
        BookingLine updatedBookingLine = bookingLineRepository.findById(bookingLine.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBookingLine are not directly saved in db
        em.detach(updatedBookingLine);
        updatedBookingLine
            .priceAtTime(UPDATED_PRICE_AT_TIME)
            .discount(UPDATED_DISCOUNT)
            .discountReason(UPDATED_DISCOUNT_REASON)
            .clientId(UPDATED_CLIENT_ID);
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(updatedBookingLine);

        restBookingLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingLineDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingLineDTO))
            )
            .andExpect(status().isOk());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBookingLineToMatchAllProperties(updatedBookingLine);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<BookingLine> bookingLineSearchList = Streamable.of(bookingLineSearchRepository.findAll()).toList();
                BookingLine testBookingLineSearch = bookingLineSearchList.get(searchDatabaseSizeAfter - 1);

                assertBookingLineAllPropertiesEquals(testBookingLineSearch, updatedBookingLine);
            });
    }

    @Test
    @Transactional
    void putNonExistingBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingLineDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingLineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateBookingLineWithPatch() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bookingLine using partial update
        BookingLine partialUpdatedBookingLine = new BookingLine();
        partialUpdatedBookingLine.setId(bookingLine.getId());

        partialUpdatedBookingLine.priceAtTime(UPDATED_PRICE_AT_TIME).discount(UPDATED_DISCOUNT).clientId(UPDATED_CLIENT_ID);

        restBookingLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBookingLine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBookingLine))
            )
            .andExpect(status().isOk());

        // Validate the BookingLine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingLineUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedBookingLine, bookingLine),
            getPersistedBookingLine(bookingLine)
        );
    }

    @Test
    @Transactional
    void fullUpdateBookingLineWithPatch() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bookingLine using partial update
        BookingLine partialUpdatedBookingLine = new BookingLine();
        partialUpdatedBookingLine.setId(bookingLine.getId());

        partialUpdatedBookingLine
            .priceAtTime(UPDATED_PRICE_AT_TIME)
            .discount(UPDATED_DISCOUNT)
            .discountReason(UPDATED_DISCOUNT_REASON)
            .clientId(UPDATED_CLIENT_ID);

        restBookingLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBookingLine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBookingLine))
            )
            .andExpect(status().isOk());

        // Validate the BookingLine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingLineUpdatableFieldsEquals(partialUpdatedBookingLine, getPersistedBookingLine(partialUpdatedBookingLine));
    }

    @Test
    @Transactional
    void patchNonExistingBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bookingLineDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBookingLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        bookingLine.setId(longCount.incrementAndGet());

        // Create the BookingLine
        BookingLineDTO bookingLineDTO = bookingLineMapper.toDto(bookingLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingLineMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bookingLineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BookingLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteBookingLine() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);
        bookingLineRepository.save(bookingLine);
        bookingLineSearchRepository.save(bookingLine);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the bookingLine
        restBookingLineMockMvc
            .perform(delete(ENTITY_API_URL_ID, bookingLine.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingLineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchBookingLine() throws Exception {
        // Initialize the database
        insertedBookingLine = bookingLineRepository.saveAndFlush(bookingLine);
        bookingLineSearchRepository.save(bookingLine);

        // Search the bookingLine
        restBookingLineMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + bookingLine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bookingLine.getId().intValue())))
            .andExpect(jsonPath("$.[*].priceAtTime").value(hasItem(sameNumber(DEFAULT_PRICE_AT_TIME))))
            .andExpect(jsonPath("$.[*].discount").value(hasItem(sameNumber(DEFAULT_DISCOUNT))))
            .andExpect(jsonPath("$.[*].discountReason").value(hasItem(DEFAULT_DISCOUNT_REASON)))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    protected long getRepositoryCount() {
        return bookingLineRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected BookingLine getPersistedBookingLine(BookingLine bookingLine) {
        return bookingLineRepository.findById(bookingLine.getId()).orElseThrow();
    }

    protected void assertPersistedBookingLineToMatchAllProperties(BookingLine expectedBookingLine) {
        assertBookingLineAllPropertiesEquals(expectedBookingLine, getPersistedBookingLine(expectedBookingLine));
    }

    protected void assertPersistedBookingLineToMatchUpdatableProperties(BookingLine expectedBookingLine) {
        assertBookingLineAllUpdatablePropertiesEquals(expectedBookingLine, getPersistedBookingLine(expectedBookingLine));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.BookingEventAsserts.*;
import static com.remotiex.clinicos.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingEvent;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.repository.BookingEventRepository;
import com.remotiex.clinicos.repository.search.BookingEventSearchRepository;
import com.remotiex.clinicos.service.dto.BookingEventDTO;
import com.remotiex.clinicos.service.mapper.BookingEventMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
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
 * Integration tests for the {@link BookingEventResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class BookingEventResourceIT {

    private static final BookingState DEFAULT_FROM_STATE = BookingState.PENDING_PAYMENT;
    private static final BookingState UPDATED_FROM_STATE = BookingState.PENDING_APPROVAL;

    private static final BookingState DEFAULT_TO_STATE = BookingState.PENDING_PAYMENT;
    private static final BookingState UPDATED_TO_STATE = BookingState.PENDING_APPROVAL;

    private static final ActorKind DEFAULT_ACTOR_KIND = ActorKind.USER;
    private static final ActorKind UPDATED_ACTOR_KIND = ActorKind.PATIENT;

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final String DEFAULT_META = "AAAAAAAAAA";
    private static final String UPDATED_META = "BBBBBBBBBB";

    private static final Instant DEFAULT_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/booking-events";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/booking-events/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BookingEventRepository bookingEventRepository;

    @Autowired
    private BookingEventMapper bookingEventMapper;

    @Autowired
    private BookingEventSearchRepository bookingEventSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBookingEventMockMvc;

    private BookingEvent bookingEvent;

    private BookingEvent insertedBookingEvent;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BookingEvent createEntity(EntityManager em) {
        BookingEvent bookingEvent = new BookingEvent()
            .fromState(DEFAULT_FROM_STATE)
            .toState(DEFAULT_TO_STATE)
            .actorKind(DEFAULT_ACTOR_KIND)
            .reason(DEFAULT_REASON)
            .meta(DEFAULT_META)
            .at(DEFAULT_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        bookingEvent.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        bookingEvent.setBooking(booking);
        return bookingEvent;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BookingEvent createUpdatedEntity(EntityManager em) {
        BookingEvent updatedBookingEvent = new BookingEvent()
            .fromState(UPDATED_FROM_STATE)
            .toState(UPDATED_TO_STATE)
            .actorKind(UPDATED_ACTOR_KIND)
            .reason(UPDATED_REASON)
            .meta(UPDATED_META)
            .at(UPDATED_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedBookingEvent.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createUpdatedEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        updatedBookingEvent.setBooking(booking);
        return updatedBookingEvent;
    }

    @BeforeEach
    void initTest() {
        bookingEvent = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedBookingEvent != null) {
            bookingEventRepository.delete(insertedBookingEvent);
            bookingEventSearchRepository.delete(insertedBookingEvent);
            insertedBookingEvent = null;
        }
    }

    @Test
    @Transactional
    void createBookingEvent() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);
        var returnedBookingEventDTO = om.readValue(
            restBookingEventMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BookingEventDTO.class
        );

        // Validate the BookingEvent in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBookingEvent = bookingEventMapper.toEntity(returnedBookingEventDTO);
        assertBookingEventUpdatableFieldsEquals(returnedBookingEvent, getPersistedBookingEvent(returnedBookingEvent));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedBookingEvent = returnedBookingEvent;
    }

    @Test
    @Transactional
    void createBookingEventWithExistingId() throws Exception {
        // Create the BookingEvent with an existing ID
        bookingEvent.setId(1L);
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restBookingEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isBadRequest());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkToStateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        // set the field null
        bookingEvent.setToState(null);

        // Create the BookingEvent, which fails.
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        restBookingEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkActorKindIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        // set the field null
        bookingEvent.setActorKind(null);

        // Create the BookingEvent, which fails.
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        restBookingEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        // set the field null
        bookingEvent.setAt(null);

        // Create the BookingEvent, which fails.
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        restBookingEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllBookingEvents() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);

        // Get all the bookingEventList
        restBookingEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bookingEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromState").value(hasItem(DEFAULT_FROM_STATE.toString())))
            .andExpect(jsonPath("$.[*].toState").value(hasItem(DEFAULT_TO_STATE.toString())))
            .andExpect(jsonPath("$.[*].actorKind").value(hasItem(DEFAULT_ACTOR_KIND.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].meta").value(hasItem(DEFAULT_META)))
            .andExpect(jsonPath("$.[*].at").value(hasItem(DEFAULT_AT.toString())));
    }

    @Test
    @Transactional
    void getBookingEvent() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);

        // Get the bookingEvent
        restBookingEventMockMvc
            .perform(get(ENTITY_API_URL_ID, bookingEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(bookingEvent.getId().intValue()))
            .andExpect(jsonPath("$.fromState").value(DEFAULT_FROM_STATE.toString()))
            .andExpect(jsonPath("$.toState").value(DEFAULT_TO_STATE.toString()))
            .andExpect(jsonPath("$.actorKind").value(DEFAULT_ACTOR_KIND.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.meta").value(DEFAULT_META))
            .andExpect(jsonPath("$.at").value(DEFAULT_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingBookingEvent() throws Exception {
        // Get the bookingEvent
        restBookingEventMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBookingEvent() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        bookingEventSearchRepository.save(bookingEvent);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());

        // Update the bookingEvent
        BookingEvent updatedBookingEvent = bookingEventRepository.findById(bookingEvent.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBookingEvent are not directly saved in db
        em.detach(updatedBookingEvent);
        updatedBookingEvent
            .fromState(UPDATED_FROM_STATE)
            .toState(UPDATED_TO_STATE)
            .actorKind(UPDATED_ACTOR_KIND)
            .reason(UPDATED_REASON)
            .meta(UPDATED_META)
            .at(UPDATED_AT);
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(updatedBookingEvent);

        restBookingEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingEventDTO))
            )
            .andExpect(status().isOk());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBookingEventToMatchAllProperties(updatedBookingEvent);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<BookingEvent> bookingEventSearchList = Streamable.of(bookingEventSearchRepository.findAll()).toList();
                BookingEvent testBookingEventSearch = bookingEventSearchList.get(searchDatabaseSizeAfter - 1);

                assertBookingEventAllPropertiesEquals(testBookingEventSearch, updatedBookingEvent);
            });
    }

    @Test
    @Transactional
    void putNonExistingBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateBookingEventWithPatch() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bookingEvent using partial update
        BookingEvent partialUpdatedBookingEvent = new BookingEvent();
        partialUpdatedBookingEvent.setId(bookingEvent.getId());

        partialUpdatedBookingEvent.reason(UPDATED_REASON);

        restBookingEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBookingEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBookingEvent))
            )
            .andExpect(status().isOk());

        // Validate the BookingEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingEventUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedBookingEvent, bookingEvent),
            getPersistedBookingEvent(bookingEvent)
        );
    }

    @Test
    @Transactional
    void fullUpdateBookingEventWithPatch() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bookingEvent using partial update
        BookingEvent partialUpdatedBookingEvent = new BookingEvent();
        partialUpdatedBookingEvent.setId(bookingEvent.getId());

        partialUpdatedBookingEvent
            .fromState(UPDATED_FROM_STATE)
            .toState(UPDATED_TO_STATE)
            .actorKind(UPDATED_ACTOR_KIND)
            .reason(UPDATED_REASON)
            .meta(UPDATED_META)
            .at(UPDATED_AT);

        restBookingEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBookingEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBookingEvent))
            )
            .andExpect(status().isOk());

        // Validate the BookingEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingEventUpdatableFieldsEquals(partialUpdatedBookingEvent, getPersistedBookingEvent(partialUpdatedBookingEvent));
    }

    @Test
    @Transactional
    void patchNonExistingBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bookingEventDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBookingEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        bookingEvent.setId(longCount.incrementAndGet());

        // Create the BookingEvent
        BookingEventDTO bookingEventDTO = bookingEventMapper.toDto(bookingEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingEventMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bookingEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BookingEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteBookingEvent() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);
        bookingEventRepository.save(bookingEvent);
        bookingEventSearchRepository.save(bookingEvent);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the bookingEvent
        restBookingEventMockMvc
            .perform(delete(ENTITY_API_URL_ID, bookingEvent.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchBookingEvent() throws Exception {
        // Initialize the database
        insertedBookingEvent = bookingEventRepository.saveAndFlush(bookingEvent);
        bookingEventSearchRepository.save(bookingEvent);

        // Search the bookingEvent
        restBookingEventMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + bookingEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bookingEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromState").value(hasItem(DEFAULT_FROM_STATE.toString())))
            .andExpect(jsonPath("$.[*].toState").value(hasItem(DEFAULT_TO_STATE.toString())))
            .andExpect(jsonPath("$.[*].actorKind").value(hasItem(DEFAULT_ACTOR_KIND.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].meta").value(hasItem(DEFAULT_META.toString())))
            .andExpect(jsonPath("$.[*].at").value(hasItem(DEFAULT_AT.toString())));
    }

    protected long getRepositoryCount() {
        return bookingEventRepository.count();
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

    protected BookingEvent getPersistedBookingEvent(BookingEvent bookingEvent) {
        return bookingEventRepository.findById(bookingEvent.getId()).orElseThrow();
    }

    protected void assertPersistedBookingEventToMatchAllProperties(BookingEvent expectedBookingEvent) {
        assertBookingEventAllPropertiesEquals(expectedBookingEvent, getPersistedBookingEvent(expectedBookingEvent));
    }

    protected void assertPersistedBookingEventToMatchUpdatableProperties(BookingEvent expectedBookingEvent) {
        assertBookingEventAllUpdatablePropertiesEquals(expectedBookingEvent, getPersistedBookingEvent(expectedBookingEvent));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.BookingAsserts.*;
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
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.enumeration.BookingSource;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.repository.BookingRepository;
import com.remotiex.clinicos.repository.search.BookingSearchRepository;
import com.remotiex.clinicos.service.BookingService;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.mapper.BookingMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link BookingResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class BookingResourceIT {

    private static final BookingState DEFAULT_STATE = BookingState.PENDING_PAYMENT;
    private static final BookingState UPDATED_STATE = BookingState.PENDING_APPROVAL;

    private static final Integer DEFAULT_QUEUE_NUMBER = 1;
    private static final Integer UPDATED_QUEUE_NUMBER = 2;
    private static final Integer SMALLER_QUEUE_NUMBER = 1 - 1;

    private static final Integer DEFAULT_QUEUE_POSITION = 1;
    private static final Integer UPDATED_QUEUE_POSITION = 2;
    private static final Integer SMALLER_QUEUE_POSITION = 1 - 1;

    private static final BookingSource DEFAULT_SOURCE = BookingSource.RECEPTIONIST;
    private static final BookingSource UPDATED_SOURCE = BookingSource.LINK;

    private static final Boolean DEFAULT_IS_OVERBOOK = false;
    private static final Boolean UPDATED_IS_OVERBOOK = true;

    private static final Boolean DEFAULT_IS_SKIPPED = false;
    private static final Boolean UPDATED_IS_SKIPPED = true;

    private static final String DEFAULT_CANCELLATION_REASON = "AAAAAAAAAA";
    private static final String UPDATED_CANCELLATION_REASON = "BBBBBBBBBB";

    private static final Instant DEFAULT_EXPIRES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EXPIRES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final UUID DEFAULT_CLIENT_ID = UUID.randomUUID();
    private static final UUID UPDATED_CLIENT_ID = UUID.randomUUID();

    private static final String ENTITY_API_URL = "/api/bookings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/bookings/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BookingRepository bookingRepository;

    @Mock
    private BookingRepository bookingRepositoryMock;

    @Autowired
    private BookingMapper bookingMapper;

    @Mock
    private BookingService bookingServiceMock;

    @Autowired
    private BookingSearchRepository bookingSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBookingMockMvc;

    private Booking booking;

    private Booking insertedBooking;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Booking createEntity(EntityManager em) {
        Booking booking = new Booking()
            .state(DEFAULT_STATE)
            .queueNumber(DEFAULT_QUEUE_NUMBER)
            .queuePosition(DEFAULT_QUEUE_POSITION)
            .source(DEFAULT_SOURCE)
            .isOverbook(DEFAULT_IS_OVERBOOK)
            .isSkipped(DEFAULT_IS_SKIPPED)
            .cancellationReason(DEFAULT_CANCELLATION_REASON)
            .expiresAt(DEFAULT_EXPIRES_AT)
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
        booking.setClinic(clinic);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        booking.setShiftInstance(shiftInstance);
        // Add required entity
        PatientProfile patientProfile;
        if (TestUtil.findAll(em, PatientProfile.class).isEmpty()) {
            patientProfile = PatientProfileResourceIT.createEntity(em);
            em.persist(patientProfile);
            em.flush();
        } else {
            patientProfile = TestUtil.findAll(em, PatientProfile.class).get(0);
        }
        booking.setProfile(patientProfile);
        // Add required entity
        PatientAccount patientAccount;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            patientAccount = PatientAccountResourceIT.createEntity(em);
            em.persist(patientAccount);
            em.flush();
        } else {
            patientAccount = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        booking.setAccount(patientAccount);
        return booking;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Booking createUpdatedEntity(EntityManager em) {
        Booking updatedBooking = new Booking()
            .state(UPDATED_STATE)
            .queueNumber(UPDATED_QUEUE_NUMBER)
            .queuePosition(UPDATED_QUEUE_POSITION)
            .source(UPDATED_SOURCE)
            .isOverbook(UPDATED_IS_OVERBOOK)
            .isSkipped(UPDATED_IS_SKIPPED)
            .cancellationReason(UPDATED_CANCELLATION_REASON)
            .expiresAt(UPDATED_EXPIRES_AT)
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
        updatedBooking.setClinic(clinic);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createUpdatedEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        updatedBooking.setShiftInstance(shiftInstance);
        // Add required entity
        PatientProfile patientProfile;
        if (TestUtil.findAll(em, PatientProfile.class).isEmpty()) {
            patientProfile = PatientProfileResourceIT.createUpdatedEntity(em);
            em.persist(patientProfile);
            em.flush();
        } else {
            patientProfile = TestUtil.findAll(em, PatientProfile.class).get(0);
        }
        updatedBooking.setProfile(patientProfile);
        // Add required entity
        PatientAccount patientAccount;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            patientAccount = PatientAccountResourceIT.createUpdatedEntity(em);
            em.persist(patientAccount);
            em.flush();
        } else {
            patientAccount = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        updatedBooking.setAccount(patientAccount);
        return updatedBooking;
    }

    @BeforeEach
    void initTest() {
        booking = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedBooking != null) {
            bookingRepository.delete(insertedBooking);
            bookingSearchRepository.delete(insertedBooking);
            insertedBooking = null;
        }
    }

    @Test
    @Transactional
    void createBooking() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);
        var returnedBookingDTO = om.readValue(
            restBookingMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BookingDTO.class
        );

        // Validate the Booking in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBooking = bookingMapper.toEntity(returnedBookingDTO);
        assertBookingUpdatableFieldsEquals(returnedBooking, getPersistedBooking(returnedBooking));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedBooking = returnedBooking;
    }

    @Test
    @Transactional
    void createBookingWithExistingId() throws Exception {
        // Create the Booking with an existing ID
        booking.setId(1L);
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restBookingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        // set the field null
        booking.setState(null);

        // Create the Booking, which fails.
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        restBookingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSourceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        // set the field null
        booking.setSource(null);

        // Create the Booking, which fails.
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        restBookingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsOverbookIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        // set the field null
        booking.setIsOverbook(null);

        // Create the Booking, which fails.
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        restBookingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllBookings() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList
        restBookingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(booking.getId().intValue())))
            .andExpect(jsonPath("$.[*].state").value(hasItem(DEFAULT_STATE.toString())))
            .andExpect(jsonPath("$.[*].queueNumber").value(hasItem(DEFAULT_QUEUE_NUMBER)))
            .andExpect(jsonPath("$.[*].queuePosition").value(hasItem(DEFAULT_QUEUE_POSITION)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].isOverbook").value(hasItem(DEFAULT_IS_OVERBOOK)))
            .andExpect(jsonPath("$.[*].isSkipped").value(hasItem(DEFAULT_IS_SKIPPED)))
            .andExpect(jsonPath("$.[*].cancellationReason").value(hasItem(DEFAULT_CANCELLATION_REASON)))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllBookingsWithEagerRelationshipsIsEnabled() throws Exception {
        when(bookingServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restBookingMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(bookingServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllBookingsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(bookingServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restBookingMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(bookingRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getBooking() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get the booking
        restBookingMockMvc
            .perform(get(ENTITY_API_URL_ID, booking.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(booking.getId().intValue()))
            .andExpect(jsonPath("$.state").value(DEFAULT_STATE.toString()))
            .andExpect(jsonPath("$.queueNumber").value(DEFAULT_QUEUE_NUMBER))
            .andExpect(jsonPath("$.queuePosition").value(DEFAULT_QUEUE_POSITION))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.isOverbook").value(DEFAULT_IS_OVERBOOK))
            .andExpect(jsonPath("$.isSkipped").value(DEFAULT_IS_SKIPPED))
            .andExpect(jsonPath("$.cancellationReason").value(DEFAULT_CANCELLATION_REASON))
            .andExpect(jsonPath("$.expiresAt").value(DEFAULT_EXPIRES_AT.toString()))
            .andExpect(jsonPath("$.clientId").value(DEFAULT_CLIENT_ID.toString()));
    }

    @Test
    @Transactional
    void getBookingsByIdFiltering() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        Long id = booking.getId();

        defaultBookingFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultBookingFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultBookingFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllBookingsByStateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where state equals to
        defaultBookingFiltering("state.equals=" + DEFAULT_STATE, "state.equals=" + UPDATED_STATE);
    }

    @Test
    @Transactional
    void getAllBookingsByStateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where state in
        defaultBookingFiltering("state.in=" + DEFAULT_STATE + "," + UPDATED_STATE, "state.in=" + UPDATED_STATE);
    }

    @Test
    @Transactional
    void getAllBookingsByStateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where state is not null
        defaultBookingFiltering("state.specified=true", "state.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber equals to
        defaultBookingFiltering("queueNumber.equals=" + DEFAULT_QUEUE_NUMBER, "queueNumber.equals=" + UPDATED_QUEUE_NUMBER);
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber in
        defaultBookingFiltering(
            "queueNumber.in=" + DEFAULT_QUEUE_NUMBER + "," + UPDATED_QUEUE_NUMBER,
            "queueNumber.in=" + UPDATED_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber is not null
        defaultBookingFiltering("queueNumber.specified=true", "queueNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber is greater than or equal to
        defaultBookingFiltering(
            "queueNumber.greaterThanOrEqual=" + DEFAULT_QUEUE_NUMBER,
            "queueNumber.greaterThanOrEqual=" + UPDATED_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber is less than or equal to
        defaultBookingFiltering(
            "queueNumber.lessThanOrEqual=" + DEFAULT_QUEUE_NUMBER,
            "queueNumber.lessThanOrEqual=" + SMALLER_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber is less than
        defaultBookingFiltering("queueNumber.lessThan=" + UPDATED_QUEUE_NUMBER, "queueNumber.lessThan=" + DEFAULT_QUEUE_NUMBER);
    }

    @Test
    @Transactional
    void getAllBookingsByQueueNumberIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queueNumber is greater than
        defaultBookingFiltering("queueNumber.greaterThan=" + SMALLER_QUEUE_NUMBER, "queueNumber.greaterThan=" + DEFAULT_QUEUE_NUMBER);
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition equals to
        defaultBookingFiltering("queuePosition.equals=" + DEFAULT_QUEUE_POSITION, "queuePosition.equals=" + UPDATED_QUEUE_POSITION);
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition in
        defaultBookingFiltering(
            "queuePosition.in=" + DEFAULT_QUEUE_POSITION + "," + UPDATED_QUEUE_POSITION,
            "queuePosition.in=" + UPDATED_QUEUE_POSITION
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition is not null
        defaultBookingFiltering("queuePosition.specified=true", "queuePosition.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition is greater than or equal to
        defaultBookingFiltering(
            "queuePosition.greaterThanOrEqual=" + DEFAULT_QUEUE_POSITION,
            "queuePosition.greaterThanOrEqual=" + UPDATED_QUEUE_POSITION
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition is less than or equal to
        defaultBookingFiltering(
            "queuePosition.lessThanOrEqual=" + DEFAULT_QUEUE_POSITION,
            "queuePosition.lessThanOrEqual=" + SMALLER_QUEUE_POSITION
        );
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition is less than
        defaultBookingFiltering("queuePosition.lessThan=" + UPDATED_QUEUE_POSITION, "queuePosition.lessThan=" + DEFAULT_QUEUE_POSITION);
    }

    @Test
    @Transactional
    void getAllBookingsByQueuePositionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where queuePosition is greater than
        defaultBookingFiltering(
            "queuePosition.greaterThan=" + SMALLER_QUEUE_POSITION,
            "queuePosition.greaterThan=" + DEFAULT_QUEUE_POSITION
        );
    }

    @Test
    @Transactional
    void getAllBookingsBySourceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where source equals to
        defaultBookingFiltering("source.equals=" + DEFAULT_SOURCE, "source.equals=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllBookingsBySourceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where source in
        defaultBookingFiltering("source.in=" + DEFAULT_SOURCE + "," + UPDATED_SOURCE, "source.in=" + UPDATED_SOURCE);
    }

    @Test
    @Transactional
    void getAllBookingsBySourceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where source is not null
        defaultBookingFiltering("source.specified=true", "source.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByIsOverbookIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isOverbook equals to
        defaultBookingFiltering("isOverbook.equals=" + DEFAULT_IS_OVERBOOK, "isOverbook.equals=" + UPDATED_IS_OVERBOOK);
    }

    @Test
    @Transactional
    void getAllBookingsByIsOverbookIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isOverbook in
        defaultBookingFiltering("isOverbook.in=" + DEFAULT_IS_OVERBOOK + "," + UPDATED_IS_OVERBOOK, "isOverbook.in=" + UPDATED_IS_OVERBOOK);
    }

    @Test
    @Transactional
    void getAllBookingsByIsOverbookIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isOverbook is not null
        defaultBookingFiltering("isOverbook.specified=true", "isOverbook.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByIsSkippedIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isSkipped equals to
        defaultBookingFiltering("isSkipped.equals=" + DEFAULT_IS_SKIPPED, "isSkipped.equals=" + UPDATED_IS_SKIPPED);
    }

    @Test
    @Transactional
    void getAllBookingsByIsSkippedIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isSkipped in
        defaultBookingFiltering("isSkipped.in=" + DEFAULT_IS_SKIPPED + "," + UPDATED_IS_SKIPPED, "isSkipped.in=" + UPDATED_IS_SKIPPED);
    }

    @Test
    @Transactional
    void getAllBookingsByIsSkippedIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where isSkipped is not null
        defaultBookingFiltering("isSkipped.specified=true", "isSkipped.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByCancellationReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where cancellationReason equals to
        defaultBookingFiltering(
            "cancellationReason.equals=" + DEFAULT_CANCELLATION_REASON,
            "cancellationReason.equals=" + UPDATED_CANCELLATION_REASON
        );
    }

    @Test
    @Transactional
    void getAllBookingsByCancellationReasonIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where cancellationReason in
        defaultBookingFiltering(
            "cancellationReason.in=" + DEFAULT_CANCELLATION_REASON + "," + UPDATED_CANCELLATION_REASON,
            "cancellationReason.in=" + UPDATED_CANCELLATION_REASON
        );
    }

    @Test
    @Transactional
    void getAllBookingsByCancellationReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where cancellationReason is not null
        defaultBookingFiltering("cancellationReason.specified=true", "cancellationReason.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByCancellationReasonContainsSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where cancellationReason contains
        defaultBookingFiltering(
            "cancellationReason.contains=" + DEFAULT_CANCELLATION_REASON,
            "cancellationReason.contains=" + UPDATED_CANCELLATION_REASON
        );
    }

    @Test
    @Transactional
    void getAllBookingsByCancellationReasonNotContainsSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where cancellationReason does not contain
        defaultBookingFiltering(
            "cancellationReason.doesNotContain=" + UPDATED_CANCELLATION_REASON,
            "cancellationReason.doesNotContain=" + DEFAULT_CANCELLATION_REASON
        );
    }

    @Test
    @Transactional
    void getAllBookingsByExpiresAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where expiresAt equals to
        defaultBookingFiltering("expiresAt.equals=" + DEFAULT_EXPIRES_AT, "expiresAt.equals=" + UPDATED_EXPIRES_AT);
    }

    @Test
    @Transactional
    void getAllBookingsByExpiresAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where expiresAt in
        defaultBookingFiltering("expiresAt.in=" + DEFAULT_EXPIRES_AT + "," + UPDATED_EXPIRES_AT, "expiresAt.in=" + UPDATED_EXPIRES_AT);
    }

    @Test
    @Transactional
    void getAllBookingsByExpiresAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where expiresAt is not null
        defaultBookingFiltering("expiresAt.specified=true", "expiresAt.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByClientIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where clientId equals to
        defaultBookingFiltering("clientId.equals=" + DEFAULT_CLIENT_ID, "clientId.equals=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllBookingsByClientIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where clientId in
        defaultBookingFiltering("clientId.in=" + DEFAULT_CLIENT_ID + "," + UPDATED_CLIENT_ID, "clientId.in=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllBookingsByClientIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        // Get all the bookingList where clientId is not null
        defaultBookingFiltering("clientId.specified=true", "clientId.specified=false");
    }

    @Test
    @Transactional
    void getAllBookingsByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        booking.setClinic(clinic);
        bookingRepository.saveAndFlush(booking);
        Long clinicId = clinic.getId();
        // Get all the bookingList where clinic equals to clinicId
        defaultBookingShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the bookingList where clinic equals to (clinicId + 1)
        defaultBookingShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByShiftInstanceIsEqualToSomething() throws Exception {
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            shiftInstance = ShiftInstanceResourceIT.createEntity(em);
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        em.persist(shiftInstance);
        em.flush();
        booking.setShiftInstance(shiftInstance);
        bookingRepository.saveAndFlush(booking);
        Long shiftInstanceId = shiftInstance.getId();
        // Get all the bookingList where shiftInstance equals to shiftInstanceId
        defaultBookingShouldBeFound("shiftInstanceId.equals=" + shiftInstanceId);

        // Get all the bookingList where shiftInstance equals to (shiftInstanceId + 1)
        defaultBookingShouldNotBeFound("shiftInstanceId.equals=" + (shiftInstanceId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByProfileIsEqualToSomething() throws Exception {
        PatientProfile profile;
        if (TestUtil.findAll(em, PatientProfile.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            profile = PatientProfileResourceIT.createEntity(em);
        } else {
            profile = TestUtil.findAll(em, PatientProfile.class).get(0);
        }
        em.persist(profile);
        em.flush();
        booking.setProfile(profile);
        bookingRepository.saveAndFlush(booking);
        Long profileId = profile.getId();
        // Get all the bookingList where profile equals to profileId
        defaultBookingShouldBeFound("profileId.equals=" + profileId);

        // Get all the bookingList where profile equals to (profileId + 1)
        defaultBookingShouldNotBeFound("profileId.equals=" + (profileId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByAccountIsEqualToSomething() throws Exception {
        PatientAccount account;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            account = PatientAccountResourceIT.createEntity(em);
        } else {
            account = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        em.persist(account);
        em.flush();
        booking.setAccount(account);
        bookingRepository.saveAndFlush(booking);
        Long accountId = account.getId();
        // Get all the bookingList where account equals to accountId
        defaultBookingShouldBeFound("accountId.equals=" + accountId);

        // Get all the bookingList where account equals to (accountId + 1)
        defaultBookingShouldNotBeFound("accountId.equals=" + (accountId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByVisitTypeServiceIsEqualToSomething() throws Exception {
        ServiceItem visitTypeService;
        if (TestUtil.findAll(em, ServiceItem.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            visitTypeService = ServiceItemResourceIT.createEntity(em);
        } else {
            visitTypeService = TestUtil.findAll(em, ServiceItem.class).get(0);
        }
        em.persist(visitTypeService);
        em.flush();
        booking.setVisitTypeService(visitTypeService);
        bookingRepository.saveAndFlush(booking);
        Long visitTypeServiceId = visitTypeService.getId();
        // Get all the bookingList where visitTypeService equals to visitTypeServiceId
        defaultBookingShouldBeFound("visitTypeServiceId.equals=" + visitTypeServiceId);

        // Get all the bookingList where visitTypeService equals to (visitTypeServiceId + 1)
        defaultBookingShouldNotBeFound("visitTypeServiceId.equals=" + (visitTypeServiceId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByParentBookingIsEqualToSomething() throws Exception {
        Booking parentBooking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            parentBooking = BookingResourceIT.createEntity(em);
        } else {
            parentBooking = TestUtil.findAll(em, Booking.class).get(0);
        }
        em.persist(parentBooking);
        em.flush();
        booking.setParentBooking(parentBooking);
        bookingRepository.saveAndFlush(booking);
        Long parentBookingId = parentBooking.getId();
        // Get all the bookingList where parentBooking equals to parentBookingId
        defaultBookingShouldBeFound("parentBookingId.equals=" + parentBookingId);

        // Get all the bookingList where parentBooking equals to (parentBookingId + 1)
        defaultBookingShouldNotBeFound("parentBookingId.equals=" + (parentBookingId + 1));
    }

    @Test
    @Transactional
    void getAllBookingsByPolicyVersionIsEqualToSomething() throws Exception {
        ClinicPolicy policyVersion;
        if (TestUtil.findAll(em, ClinicPolicy.class).isEmpty()) {
            bookingRepository.saveAndFlush(booking);
            policyVersion = ClinicPolicyResourceIT.createEntity(em);
        } else {
            policyVersion = TestUtil.findAll(em, ClinicPolicy.class).get(0);
        }
        em.persist(policyVersion);
        em.flush();
        booking.setPolicyVersion(policyVersion);
        bookingRepository.saveAndFlush(booking);
        Long policyVersionId = policyVersion.getId();
        // Get all the bookingList where policyVersion equals to policyVersionId
        defaultBookingShouldBeFound("policyVersionId.equals=" + policyVersionId);

        // Get all the bookingList where policyVersion equals to (policyVersionId + 1)
        defaultBookingShouldNotBeFound("policyVersionId.equals=" + (policyVersionId + 1));
    }

    private void defaultBookingFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultBookingShouldBeFound(shouldBeFound);
        defaultBookingShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultBookingShouldBeFound(String filter) throws Exception {
        restBookingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(booking.getId().intValue())))
            .andExpect(jsonPath("$.[*].state").value(hasItem(DEFAULT_STATE.toString())))
            .andExpect(jsonPath("$.[*].queueNumber").value(hasItem(DEFAULT_QUEUE_NUMBER)))
            .andExpect(jsonPath("$.[*].queuePosition").value(hasItem(DEFAULT_QUEUE_POSITION)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].isOverbook").value(hasItem(DEFAULT_IS_OVERBOOK)))
            .andExpect(jsonPath("$.[*].isSkipped").value(hasItem(DEFAULT_IS_SKIPPED)))
            .andExpect(jsonPath("$.[*].cancellationReason").value(hasItem(DEFAULT_CANCELLATION_REASON)))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));

        // Check, that the count call also returns 1
        restBookingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultBookingShouldNotBeFound(String filter) throws Exception {
        restBookingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restBookingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingBooking() throws Exception {
        // Get the booking
        restBookingMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBooking() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        bookingSearchRepository.save(booking);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());

        // Update the booking
        Booking updatedBooking = bookingRepository.findById(booking.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBooking are not directly saved in db
        em.detach(updatedBooking);
        updatedBooking
            .state(UPDATED_STATE)
            .queueNumber(UPDATED_QUEUE_NUMBER)
            .queuePosition(UPDATED_QUEUE_POSITION)
            .source(UPDATED_SOURCE)
            .isOverbook(UPDATED_IS_OVERBOOK)
            .isSkipped(UPDATED_IS_SKIPPED)
            .cancellationReason(UPDATED_CANCELLATION_REASON)
            .expiresAt(UPDATED_EXPIRES_AT)
            .clientId(UPDATED_CLIENT_ID);
        BookingDTO bookingDTO = bookingMapper.toDto(updatedBooking);

        restBookingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO))
            )
            .andExpect(status().isOk());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBookingToMatchAllProperties(updatedBooking);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Booking> bookingSearchList = Streamable.of(bookingSearchRepository.findAll()).toList();
                Booking testBookingSearch = bookingSearchList.get(searchDatabaseSizeAfter - 1);

                assertBookingAllPropertiesEquals(testBookingSearch, updatedBooking);
            });
    }

    @Test
    @Transactional
    void putNonExistingBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bookingDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bookingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateBookingWithPatch() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the booking using partial update
        Booking partialUpdatedBooking = new Booking();
        partialUpdatedBooking.setId(booking.getId());

        partialUpdatedBooking
            .state(UPDATED_STATE)
            .source(UPDATED_SOURCE)
            .isOverbook(UPDATED_IS_OVERBOOK)
            .cancellationReason(UPDATED_CANCELLATION_REASON)
            .expiresAt(UPDATED_EXPIRES_AT)
            .clientId(UPDATED_CLIENT_ID);

        restBookingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBooking.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBooking))
            )
            .andExpect(status().isOk());

        // Validate the Booking in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedBooking, booking), getPersistedBooking(booking));
    }

    @Test
    @Transactional
    void fullUpdateBookingWithPatch() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the booking using partial update
        Booking partialUpdatedBooking = new Booking();
        partialUpdatedBooking.setId(booking.getId());

        partialUpdatedBooking
            .state(UPDATED_STATE)
            .queueNumber(UPDATED_QUEUE_NUMBER)
            .queuePosition(UPDATED_QUEUE_POSITION)
            .source(UPDATED_SOURCE)
            .isOverbook(UPDATED_IS_OVERBOOK)
            .isSkipped(UPDATED_IS_SKIPPED)
            .cancellationReason(UPDATED_CANCELLATION_REASON)
            .expiresAt(UPDATED_EXPIRES_AT)
            .clientId(UPDATED_CLIENT_ID);

        restBookingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBooking.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBooking))
            )
            .andExpect(status().isOk());

        // Validate the Booking in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookingUpdatableFieldsEquals(partialUpdatedBooking, getPersistedBooking(partialUpdatedBooking));
    }

    @Test
    @Transactional
    void patchNonExistingBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bookingDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bookingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBooking() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        booking.setId(longCount.incrementAndGet());

        // Create the Booking
        BookingDTO bookingDTO = bookingMapper.toDto(booking);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBookingMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bookingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Booking in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteBooking() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);
        bookingRepository.save(booking);
        bookingSearchRepository.save(booking);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the booking
        restBookingMockMvc
            .perform(delete(ENTITY_API_URL_ID, booking.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(bookingSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchBooking() throws Exception {
        // Initialize the database
        insertedBooking = bookingRepository.saveAndFlush(booking);
        bookingSearchRepository.save(booking);

        // Search the booking
        restBookingMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + booking.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(booking.getId().intValue())))
            .andExpect(jsonPath("$.[*].state").value(hasItem(DEFAULT_STATE.toString())))
            .andExpect(jsonPath("$.[*].queueNumber").value(hasItem(DEFAULT_QUEUE_NUMBER)))
            .andExpect(jsonPath("$.[*].queuePosition").value(hasItem(DEFAULT_QUEUE_POSITION)))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].isOverbook").value(hasItem(DEFAULT_IS_OVERBOOK)))
            .andExpect(jsonPath("$.[*].isSkipped").value(hasItem(DEFAULT_IS_SKIPPED)))
            .andExpect(jsonPath("$.[*].cancellationReason").value(hasItem(DEFAULT_CANCELLATION_REASON)))
            .andExpect(jsonPath("$.[*].expiresAt").value(hasItem(DEFAULT_EXPIRES_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    protected long getRepositoryCount() {
        return bookingRepository.count();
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

    protected Booking getPersistedBooking(Booking booking) {
        return bookingRepository.findById(booking.getId()).orElseThrow();
    }

    protected void assertPersistedBookingToMatchAllProperties(Booking expectedBooking) {
        assertBookingAllPropertiesEquals(expectedBooking, getPersistedBooking(expectedBooking));
    }

    protected void assertPersistedBookingToMatchUpdatableProperties(Booking expectedBooking) {
        assertBookingAllUpdatablePropertiesEquals(expectedBooking, getPersistedBooking(expectedBooking));
    }
}

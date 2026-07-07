package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.LedgerTransactionAsserts.*;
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
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.LedgerTransactionRepository;
import com.remotiex.clinicos.repository.search.LedgerTransactionSearchRepository;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import com.remotiex.clinicos.service.mapper.LedgerTransactionMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link LedgerTransactionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LedgerTransactionResourceIT {

    private static final TransactionKind DEFAULT_KIND = TransactionKind.VISIT_PAYMENT;
    private static final TransactionKind UPDATED_KIND = TransactionKind.PREPAYMENT;

    private static final String DEFAULT_OVERRIDE_REASON = "AAAAAAAAAA";
    private static final String UPDATED_OVERRIDE_REASON = "BBBBBBBBBB";

    private static final Instant DEFAULT_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final UUID DEFAULT_CLIENT_ID = UUID.randomUUID();
    private static final UUID UPDATED_CLIENT_ID = UUID.randomUUID();

    private static final String ENTITY_API_URL = "/api/ledger-transactions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/ledger-transactions/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LedgerTransactionRepository ledgerTransactionRepository;

    @Autowired
    private LedgerTransactionMapper ledgerTransactionMapper;

    @Autowired
    private LedgerTransactionSearchRepository ledgerTransactionSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLedgerTransactionMockMvc;

    private LedgerTransaction ledgerTransaction;

    private LedgerTransaction insertedLedgerTransaction;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerTransaction createEntity(EntityManager em) {
        LedgerTransaction ledgerTransaction = new LedgerTransaction()
            .kind(DEFAULT_KIND)
            .overrideReason(DEFAULT_OVERRIDE_REASON)
            .at(DEFAULT_AT)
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
        ledgerTransaction.setClinic(clinic);
        return ledgerTransaction;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerTransaction createUpdatedEntity(EntityManager em) {
        LedgerTransaction updatedLedgerTransaction = new LedgerTransaction()
            .kind(UPDATED_KIND)
            .overrideReason(UPDATED_OVERRIDE_REASON)
            .at(UPDATED_AT)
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
        updatedLedgerTransaction.setClinic(clinic);
        return updatedLedgerTransaction;
    }

    @BeforeEach
    void initTest() {
        ledgerTransaction = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedLedgerTransaction != null) {
            ledgerTransactionRepository.delete(insertedLedgerTransaction);
            ledgerTransactionSearchRepository.delete(insertedLedgerTransaction);
            insertedLedgerTransaction = null;
        }
    }

    @Test
    @Transactional
    void createLedgerTransaction() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);
        var returnedLedgerTransactionDTO = om.readValue(
            restLedgerTransactionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerTransactionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LedgerTransactionDTO.class
        );

        // Validate the LedgerTransaction in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLedgerTransaction = ledgerTransactionMapper.toEntity(returnedLedgerTransactionDTO);
        assertLedgerTransactionUpdatableFieldsEquals(returnedLedgerTransaction, getPersistedLedgerTransaction(returnedLedgerTransaction));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedLedgerTransaction = returnedLedgerTransaction;
    }

    @Test
    @Transactional
    void createLedgerTransactionWithExistingId() throws Exception {
        // Create the LedgerTransaction with an existing ID
        ledgerTransaction.setId(1L);
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restLedgerTransactionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerTransactionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkKindIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        // set the field null
        ledgerTransaction.setKind(null);

        // Create the LedgerTransaction, which fails.
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        restLedgerTransactionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerTransactionDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        // set the field null
        ledgerTransaction.setAt(null);

        // Create the LedgerTransaction, which fails.
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        restLedgerTransactionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerTransactionDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllLedgerTransactions() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerTransaction.getId().intValue())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].overrideReason").value(hasItem(DEFAULT_OVERRIDE_REASON)))
            .andExpect(jsonPath("$.[*].at").value(hasItem(DEFAULT_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    @Test
    @Transactional
    void getLedgerTransaction() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get the ledgerTransaction
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL_ID, ledgerTransaction.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ledgerTransaction.getId().intValue()))
            .andExpect(jsonPath("$.kind").value(DEFAULT_KIND.toString()))
            .andExpect(jsonPath("$.overrideReason").value(DEFAULT_OVERRIDE_REASON))
            .andExpect(jsonPath("$.at").value(DEFAULT_AT.toString()))
            .andExpect(jsonPath("$.clientId").value(DEFAULT_CLIENT_ID.toString()));
    }

    @Test
    @Transactional
    void getLedgerTransactionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        Long id = ledgerTransaction.getId();

        defaultLedgerTransactionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultLedgerTransactionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultLedgerTransactionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByKindIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where kind equals to
        defaultLedgerTransactionFiltering("kind.equals=" + DEFAULT_KIND, "kind.equals=" + UPDATED_KIND);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByKindIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where kind in
        defaultLedgerTransactionFiltering("kind.in=" + DEFAULT_KIND + "," + UPDATED_KIND, "kind.in=" + UPDATED_KIND);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByKindIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where kind is not null
        defaultLedgerTransactionFiltering("kind.specified=true", "kind.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByOverrideReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where overrideReason equals to
        defaultLedgerTransactionFiltering(
            "overrideReason.equals=" + DEFAULT_OVERRIDE_REASON,
            "overrideReason.equals=" + UPDATED_OVERRIDE_REASON
        );
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByOverrideReasonIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where overrideReason in
        defaultLedgerTransactionFiltering(
            "overrideReason.in=" + DEFAULT_OVERRIDE_REASON + "," + UPDATED_OVERRIDE_REASON,
            "overrideReason.in=" + UPDATED_OVERRIDE_REASON
        );
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByOverrideReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where overrideReason is not null
        defaultLedgerTransactionFiltering("overrideReason.specified=true", "overrideReason.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByOverrideReasonContainsSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where overrideReason contains
        defaultLedgerTransactionFiltering(
            "overrideReason.contains=" + DEFAULT_OVERRIDE_REASON,
            "overrideReason.contains=" + UPDATED_OVERRIDE_REASON
        );
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByOverrideReasonNotContainsSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where overrideReason does not contain
        defaultLedgerTransactionFiltering(
            "overrideReason.doesNotContain=" + UPDATED_OVERRIDE_REASON,
            "overrideReason.doesNotContain=" + DEFAULT_OVERRIDE_REASON
        );
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where at equals to
        defaultLedgerTransactionFiltering("at.equals=" + DEFAULT_AT, "at.equals=" + UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where at in
        defaultLedgerTransactionFiltering("at.in=" + DEFAULT_AT + "," + UPDATED_AT, "at.in=" + UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where at is not null
        defaultLedgerTransactionFiltering("at.specified=true", "at.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByClientIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where clientId equals to
        defaultLedgerTransactionFiltering("clientId.equals=" + DEFAULT_CLIENT_ID, "clientId.equals=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByClientIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where clientId in
        defaultLedgerTransactionFiltering("clientId.in=" + DEFAULT_CLIENT_ID + "," + UPDATED_CLIENT_ID, "clientId.in=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByClientIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        // Get all the ledgerTransactionList where clientId is not null
        defaultLedgerTransactionFiltering("clientId.specified=true", "clientId.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        ledgerTransaction.setClinic(clinic);
        ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        Long clinicId = clinic.getId();
        // Get all the ledgerTransactionList where clinic equals to clinicId
        defaultLedgerTransactionShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the ledgerTransactionList where clinic equals to (clinicId + 1)
        defaultLedgerTransactionShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByBookingIsEqualToSomething() throws Exception {
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
            booking = BookingResourceIT.createEntity(em);
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        em.persist(booking);
        em.flush();
        ledgerTransaction.setBooking(booking);
        ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        Long bookingId = booking.getId();
        // Get all the ledgerTransactionList where booking equals to bookingId
        defaultLedgerTransactionShouldBeFound("bookingId.equals=" + bookingId);

        // Get all the ledgerTransactionList where booking equals to (bookingId + 1)
        defaultLedgerTransactionShouldNotBeFound("bookingId.equals=" + (bookingId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByShiftInstanceIsEqualToSomething() throws Exception {
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
            shiftInstance = ShiftInstanceResourceIT.createEntity(em);
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        em.persist(shiftInstance);
        em.flush();
        ledgerTransaction.setShiftInstance(shiftInstance);
        ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        Long shiftInstanceId = shiftInstance.getId();
        // Get all the ledgerTransactionList where shiftInstance equals to shiftInstanceId
        defaultLedgerTransactionShouldBeFound("shiftInstanceId.equals=" + shiftInstanceId);

        // Get all the ledgerTransactionList where shiftInstance equals to (shiftInstanceId + 1)
        defaultLedgerTransactionShouldNotBeFound("shiftInstanceId.equals=" + (shiftInstanceId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByReversesTransactionIsEqualToSomething() throws Exception {
        LedgerTransaction reversesTransaction;
        if (TestUtil.findAll(em, LedgerTransaction.class).isEmpty()) {
            ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
            reversesTransaction = LedgerTransactionResourceIT.createEntity(em);
        } else {
            reversesTransaction = TestUtil.findAll(em, LedgerTransaction.class).get(0);
        }
        em.persist(reversesTransaction);
        em.flush();
        ledgerTransaction.setReversesTransaction(reversesTransaction);
        ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        Long reversesTransactionId = reversesTransaction.getId();
        // Get all the ledgerTransactionList where reversesTransaction equals to reversesTransactionId
        defaultLedgerTransactionShouldBeFound("reversesTransactionId.equals=" + reversesTransactionId);

        // Get all the ledgerTransactionList where reversesTransaction equals to (reversesTransactionId + 1)
        defaultLedgerTransactionShouldNotBeFound("reversesTransactionId.equals=" + (reversesTransactionId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerTransactionsByCreatedByIsEqualToSomething() throws Exception {
        UserProfile createdBy;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
            createdBy = UserProfileResourceIT.createEntity();
        } else {
            createdBy = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(createdBy);
        em.flush();
        ledgerTransaction.setCreatedBy(createdBy);
        ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        Long createdById = createdBy.getId();
        // Get all the ledgerTransactionList where createdBy equals to createdById
        defaultLedgerTransactionShouldBeFound("createdById.equals=" + createdById);

        // Get all the ledgerTransactionList where createdBy equals to (createdById + 1)
        defaultLedgerTransactionShouldNotBeFound("createdById.equals=" + (createdById + 1));
    }

    private void defaultLedgerTransactionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultLedgerTransactionShouldBeFound(shouldBeFound);
        defaultLedgerTransactionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultLedgerTransactionShouldBeFound(String filter) throws Exception {
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerTransaction.getId().intValue())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].overrideReason").value(hasItem(DEFAULT_OVERRIDE_REASON)))
            .andExpect(jsonPath("$.[*].at").value(hasItem(DEFAULT_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));

        // Check, that the count call also returns 1
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultLedgerTransactionShouldNotBeFound(String filter) throws Exception {
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingLedgerTransaction() throws Exception {
        // Get the ledgerTransaction
        restLedgerTransactionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLedgerTransaction() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        ledgerTransactionSearchRepository.save(ledgerTransaction);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());

        // Update the ledgerTransaction
        LedgerTransaction updatedLedgerTransaction = ledgerTransactionRepository.findById(ledgerTransaction.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLedgerTransaction are not directly saved in db
        em.detach(updatedLedgerTransaction);
        updatedLedgerTransaction.kind(UPDATED_KIND).overrideReason(UPDATED_OVERRIDE_REASON).at(UPDATED_AT).clientId(UPDATED_CLIENT_ID);
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(updatedLedgerTransaction);

        restLedgerTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerTransactionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerTransactionDTO))
            )
            .andExpect(status().isOk());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLedgerTransactionToMatchAllProperties(updatedLedgerTransaction);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<LedgerTransaction> ledgerTransactionSearchList = Streamable.of(ledgerTransactionSearchRepository.findAll()).toList();
                LedgerTransaction testLedgerTransactionSearch = ledgerTransactionSearchList.get(searchDatabaseSizeAfter - 1);

                assertLedgerTransactionAllPropertiesEquals(testLedgerTransactionSearch, updatedLedgerTransaction);
            });
    }

    @Test
    @Transactional
    void putNonExistingLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerTransactionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerTransactionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateLedgerTransactionWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerTransaction using partial update
        LedgerTransaction partialUpdatedLedgerTransaction = new LedgerTransaction();
        partialUpdatedLedgerTransaction.setId(ledgerTransaction.getId());

        partialUpdatedLedgerTransaction.overrideReason(UPDATED_OVERRIDE_REASON).at(UPDATED_AT).clientId(UPDATED_CLIENT_ID);

        restLedgerTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerTransaction.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerTransaction))
            )
            .andExpect(status().isOk());

        // Validate the LedgerTransaction in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerTransactionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLedgerTransaction, ledgerTransaction),
            getPersistedLedgerTransaction(ledgerTransaction)
        );
    }

    @Test
    @Transactional
    void fullUpdateLedgerTransactionWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerTransaction using partial update
        LedgerTransaction partialUpdatedLedgerTransaction = new LedgerTransaction();
        partialUpdatedLedgerTransaction.setId(ledgerTransaction.getId());

        partialUpdatedLedgerTransaction
            .kind(UPDATED_KIND)
            .overrideReason(UPDATED_OVERRIDE_REASON)
            .at(UPDATED_AT)
            .clientId(UPDATED_CLIENT_ID);

        restLedgerTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerTransaction.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerTransaction))
            )
            .andExpect(status().isOk());

        // Validate the LedgerTransaction in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerTransactionUpdatableFieldsEquals(
            partialUpdatedLedgerTransaction,
            getPersistedLedgerTransaction(partialUpdatedLedgerTransaction)
        );
    }

    @Test
    @Transactional
    void patchNonExistingLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ledgerTransactionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerTransactionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLedgerTransaction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        ledgerTransaction.setId(longCount.incrementAndGet());

        // Create the LedgerTransaction
        LedgerTransactionDTO ledgerTransactionDTO = ledgerTransactionMapper.toDto(ledgerTransaction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerTransactionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(ledgerTransactionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerTransaction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteLedgerTransaction() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        ledgerTransactionRepository.save(ledgerTransaction);
        ledgerTransactionSearchRepository.save(ledgerTransaction);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ledgerTransaction
        restLedgerTransactionMockMvc
            .perform(delete(ENTITY_API_URL_ID, ledgerTransaction.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerTransactionSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchLedgerTransaction() throws Exception {
        // Initialize the database
        insertedLedgerTransaction = ledgerTransactionRepository.saveAndFlush(ledgerTransaction);
        ledgerTransactionSearchRepository.save(ledgerTransaction);

        // Search the ledgerTransaction
        restLedgerTransactionMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ledgerTransaction.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerTransaction.getId().intValue())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].overrideReason").value(hasItem(DEFAULT_OVERRIDE_REASON)))
            .andExpect(jsonPath("$.[*].at").value(hasItem(DEFAULT_AT.toString())))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())));
    }

    protected long getRepositoryCount() {
        return ledgerTransactionRepository.count();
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

    protected LedgerTransaction getPersistedLedgerTransaction(LedgerTransaction ledgerTransaction) {
        return ledgerTransactionRepository.findById(ledgerTransaction.getId()).orElseThrow();
    }

    protected void assertPersistedLedgerTransactionToMatchAllProperties(LedgerTransaction expectedLedgerTransaction) {
        assertLedgerTransactionAllPropertiesEquals(expectedLedgerTransaction, getPersistedLedgerTransaction(expectedLedgerTransaction));
    }

    protected void assertPersistedLedgerTransactionToMatchUpdatableProperties(LedgerTransaction expectedLedgerTransaction) {
        assertLedgerTransactionAllUpdatablePropertiesEquals(
            expectedLedgerTransaction,
            getPersistedLedgerTransaction(expectedLedgerTransaction)
        );
    }
}

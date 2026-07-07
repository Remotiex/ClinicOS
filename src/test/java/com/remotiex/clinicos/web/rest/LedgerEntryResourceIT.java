package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.LedgerEntryAsserts.*;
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
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.repository.LedgerEntryRepository;
import com.remotiex.clinicos.repository.search.LedgerEntrySearchRepository;
import com.remotiex.clinicos.service.dto.LedgerEntryDTO;
import com.remotiex.clinicos.service.mapper.LedgerEntryMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link LedgerEntryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LedgerEntryResourceIT {

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);
    private static final BigDecimal SMALLER_AMOUNT = new BigDecimal(1 - 1);

    private static final String DEFAULT_MEMO = "AAAAAAAAAA";
    private static final String UPDATED_MEMO = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/ledger-entries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/ledger-entries/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private LedgerEntryMapper ledgerEntryMapper;

    @Autowired
    private LedgerEntrySearchRepository ledgerEntrySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLedgerEntryMockMvc;

    private LedgerEntry ledgerEntry;

    private LedgerEntry insertedLedgerEntry;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerEntry createEntity(EntityManager em) {
        LedgerEntry ledgerEntry = new LedgerEntry().amount(DEFAULT_AMOUNT).memo(DEFAULT_MEMO);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        ledgerEntry.setClinic(clinic);
        // Add required entity
        LedgerTransaction ledgerTransaction;
        if (TestUtil.findAll(em, LedgerTransaction.class).isEmpty()) {
            ledgerTransaction = LedgerTransactionResourceIT.createEntity(em);
            em.persist(ledgerTransaction);
            em.flush();
        } else {
            ledgerTransaction = TestUtil.findAll(em, LedgerTransaction.class).get(0);
        }
        ledgerEntry.setTransaction(ledgerTransaction);
        // Add required entity
        LedgerAccount ledgerAccount;
        if (TestUtil.findAll(em, LedgerAccount.class).isEmpty()) {
            ledgerAccount = LedgerAccountResourceIT.createEntity(em);
            em.persist(ledgerAccount);
            em.flush();
        } else {
            ledgerAccount = TestUtil.findAll(em, LedgerAccount.class).get(0);
        }
        ledgerEntry.setAccount(ledgerAccount);
        return ledgerEntry;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerEntry createUpdatedEntity(EntityManager em) {
        LedgerEntry updatedLedgerEntry = new LedgerEntry().amount(UPDATED_AMOUNT).memo(UPDATED_MEMO);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedLedgerEntry.setClinic(clinic);
        // Add required entity
        LedgerTransaction ledgerTransaction;
        if (TestUtil.findAll(em, LedgerTransaction.class).isEmpty()) {
            ledgerTransaction = LedgerTransactionResourceIT.createUpdatedEntity(em);
            em.persist(ledgerTransaction);
            em.flush();
        } else {
            ledgerTransaction = TestUtil.findAll(em, LedgerTransaction.class).get(0);
        }
        updatedLedgerEntry.setTransaction(ledgerTransaction);
        // Add required entity
        LedgerAccount ledgerAccount;
        if (TestUtil.findAll(em, LedgerAccount.class).isEmpty()) {
            ledgerAccount = LedgerAccountResourceIT.createUpdatedEntity(em);
            em.persist(ledgerAccount);
            em.flush();
        } else {
            ledgerAccount = TestUtil.findAll(em, LedgerAccount.class).get(0);
        }
        updatedLedgerEntry.setAccount(ledgerAccount);
        return updatedLedgerEntry;
    }

    @BeforeEach
    void initTest() {
        ledgerEntry = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedLedgerEntry != null) {
            ledgerEntryRepository.delete(insertedLedgerEntry);
            ledgerEntrySearchRepository.delete(insertedLedgerEntry);
            insertedLedgerEntry = null;
        }
    }

    @Test
    @Transactional
    void createLedgerEntry() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);
        var returnedLedgerEntryDTO = om.readValue(
            restLedgerEntryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerEntryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LedgerEntryDTO.class
        );

        // Validate the LedgerEntry in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLedgerEntry = ledgerEntryMapper.toEntity(returnedLedgerEntryDTO);
        assertLedgerEntryUpdatableFieldsEquals(returnedLedgerEntry, getPersistedLedgerEntry(returnedLedgerEntry));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedLedgerEntry = returnedLedgerEntry;
    }

    @Test
    @Transactional
    void createLedgerEntryWithExistingId() throws Exception {
        // Create the LedgerEntry with an existing ID
        ledgerEntry.setId(1L);
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restLedgerEntryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerEntryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        // set the field null
        ledgerEntry.setAmount(null);

        // Create the LedgerEntry, which fails.
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        restLedgerEntryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerEntryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllLedgerEntries() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerEntry.getId().intValue())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].memo").value(hasItem(DEFAULT_MEMO)));
    }

    @Test
    @Transactional
    void getLedgerEntry() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get the ledgerEntry
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL_ID, ledgerEntry.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ledgerEntry.getId().intValue()))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.memo").value(DEFAULT_MEMO));
    }

    @Test
    @Transactional
    void getLedgerEntriesByIdFiltering() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        Long id = ledgerEntry.getId();

        defaultLedgerEntryFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultLedgerEntryFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultLedgerEntryFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount equals to
        defaultLedgerEntryFiltering("amount.equals=" + DEFAULT_AMOUNT, "amount.equals=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount in
        defaultLedgerEntryFiltering("amount.in=" + DEFAULT_AMOUNT + "," + UPDATED_AMOUNT, "amount.in=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount is not null
        defaultLedgerEntryFiltering("amount.specified=true", "amount.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount is greater than or equal to
        defaultLedgerEntryFiltering("amount.greaterThanOrEqual=" + DEFAULT_AMOUNT, "amount.greaterThanOrEqual=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount is less than or equal to
        defaultLedgerEntryFiltering("amount.lessThanOrEqual=" + DEFAULT_AMOUNT, "amount.lessThanOrEqual=" + SMALLER_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount is less than
        defaultLedgerEntryFiltering("amount.lessThan=" + UPDATED_AMOUNT, "amount.lessThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where amount is greater than
        defaultLedgerEntryFiltering("amount.greaterThan=" + SMALLER_AMOUNT, "amount.greaterThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByMemoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where memo equals to
        defaultLedgerEntryFiltering("memo.equals=" + DEFAULT_MEMO, "memo.equals=" + UPDATED_MEMO);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByMemoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where memo in
        defaultLedgerEntryFiltering("memo.in=" + DEFAULT_MEMO + "," + UPDATED_MEMO, "memo.in=" + UPDATED_MEMO);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByMemoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where memo is not null
        defaultLedgerEntryFiltering("memo.specified=true", "memo.specified=false");
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByMemoContainsSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where memo contains
        defaultLedgerEntryFiltering("memo.contains=" + DEFAULT_MEMO, "memo.contains=" + UPDATED_MEMO);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByMemoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        // Get all the ledgerEntryList where memo does not contain
        defaultLedgerEntryFiltering("memo.doesNotContain=" + UPDATED_MEMO, "memo.doesNotContain=" + DEFAULT_MEMO);
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            ledgerEntryRepository.saveAndFlush(ledgerEntry);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        ledgerEntry.setClinic(clinic);
        ledgerEntryRepository.saveAndFlush(ledgerEntry);
        Long clinicId = clinic.getId();
        // Get all the ledgerEntryList where clinic equals to clinicId
        defaultLedgerEntryShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the ledgerEntryList where clinic equals to (clinicId + 1)
        defaultLedgerEntryShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByTransactionIsEqualToSomething() throws Exception {
        LedgerTransaction transaction;
        if (TestUtil.findAll(em, LedgerTransaction.class).isEmpty()) {
            ledgerEntryRepository.saveAndFlush(ledgerEntry);
            transaction = LedgerTransactionResourceIT.createEntity(em);
        } else {
            transaction = TestUtil.findAll(em, LedgerTransaction.class).get(0);
        }
        em.persist(transaction);
        em.flush();
        ledgerEntry.setTransaction(transaction);
        ledgerEntryRepository.saveAndFlush(ledgerEntry);
        Long transactionId = transaction.getId();
        // Get all the ledgerEntryList where transaction equals to transactionId
        defaultLedgerEntryShouldBeFound("transactionId.equals=" + transactionId);

        // Get all the ledgerEntryList where transaction equals to (transactionId + 1)
        defaultLedgerEntryShouldNotBeFound("transactionId.equals=" + (transactionId + 1));
    }

    @Test
    @Transactional
    void getAllLedgerEntriesByAccountIsEqualToSomething() throws Exception {
        LedgerAccount account;
        if (TestUtil.findAll(em, LedgerAccount.class).isEmpty()) {
            ledgerEntryRepository.saveAndFlush(ledgerEntry);
            account = LedgerAccountResourceIT.createEntity(em);
        } else {
            account = TestUtil.findAll(em, LedgerAccount.class).get(0);
        }
        em.persist(account);
        em.flush();
        ledgerEntry.setAccount(account);
        ledgerEntryRepository.saveAndFlush(ledgerEntry);
        Long accountId = account.getId();
        // Get all the ledgerEntryList where account equals to accountId
        defaultLedgerEntryShouldBeFound("accountId.equals=" + accountId);

        // Get all the ledgerEntryList where account equals to (accountId + 1)
        defaultLedgerEntryShouldNotBeFound("accountId.equals=" + (accountId + 1));
    }

    private void defaultLedgerEntryFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultLedgerEntryShouldBeFound(shouldBeFound);
        defaultLedgerEntryShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultLedgerEntryShouldBeFound(String filter) throws Exception {
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerEntry.getId().intValue())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].memo").value(hasItem(DEFAULT_MEMO)));

        // Check, that the count call also returns 1
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultLedgerEntryShouldNotBeFound(String filter) throws Exception {
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restLedgerEntryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingLedgerEntry() throws Exception {
        // Get the ledgerEntry
        restLedgerEntryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLedgerEntry() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        ledgerEntrySearchRepository.save(ledgerEntry);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());

        // Update the ledgerEntry
        LedgerEntry updatedLedgerEntry = ledgerEntryRepository.findById(ledgerEntry.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLedgerEntry are not directly saved in db
        em.detach(updatedLedgerEntry);
        updatedLedgerEntry.amount(UPDATED_AMOUNT).memo(UPDATED_MEMO);
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(updatedLedgerEntry);

        restLedgerEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerEntryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerEntryDTO))
            )
            .andExpect(status().isOk());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLedgerEntryToMatchAllProperties(updatedLedgerEntry);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<LedgerEntry> ledgerEntrySearchList = Streamable.of(ledgerEntrySearchRepository.findAll()).toList();
                LedgerEntry testLedgerEntrySearch = ledgerEntrySearchList.get(searchDatabaseSizeAfter - 1);

                assertLedgerEntryAllPropertiesEquals(testLedgerEntrySearch, updatedLedgerEntry);
            });
    }

    @Test
    @Transactional
    void putNonExistingLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerEntryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerEntryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateLedgerEntryWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerEntry using partial update
        LedgerEntry partialUpdatedLedgerEntry = new LedgerEntry();
        partialUpdatedLedgerEntry.setId(ledgerEntry.getId());

        partialUpdatedLedgerEntry.amount(UPDATED_AMOUNT);

        restLedgerEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerEntry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerEntry))
            )
            .andExpect(status().isOk());

        // Validate the LedgerEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerEntryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLedgerEntry, ledgerEntry),
            getPersistedLedgerEntry(ledgerEntry)
        );
    }

    @Test
    @Transactional
    void fullUpdateLedgerEntryWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerEntry using partial update
        LedgerEntry partialUpdatedLedgerEntry = new LedgerEntry();
        partialUpdatedLedgerEntry.setId(ledgerEntry.getId());

        partialUpdatedLedgerEntry.amount(UPDATED_AMOUNT).memo(UPDATED_MEMO);

        restLedgerEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerEntry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerEntry))
            )
            .andExpect(status().isOk());

        // Validate the LedgerEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerEntryUpdatableFieldsEquals(partialUpdatedLedgerEntry, getPersistedLedgerEntry(partialUpdatedLedgerEntry));
    }

    @Test
    @Transactional
    void patchNonExistingLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ledgerEntryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLedgerEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        ledgerEntry.setId(longCount.incrementAndGet());

        // Create the LedgerEntry
        LedgerEntryDTO ledgerEntryDTO = ledgerEntryMapper.toDto(ledgerEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerEntryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(ledgerEntryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteLedgerEntry() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);
        ledgerEntryRepository.save(ledgerEntry);
        ledgerEntrySearchRepository.save(ledgerEntry);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ledgerEntry
        restLedgerEntryMockMvc
            .perform(delete(ENTITY_API_URL_ID, ledgerEntry.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchLedgerEntry() throws Exception {
        // Initialize the database
        insertedLedgerEntry = ledgerEntryRepository.saveAndFlush(ledgerEntry);
        ledgerEntrySearchRepository.save(ledgerEntry);

        // Search the ledgerEntry
        restLedgerEntryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ledgerEntry.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerEntry.getId().intValue())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].memo").value(hasItem(DEFAULT_MEMO)));
    }

    protected long getRepositoryCount() {
        return ledgerEntryRepository.count();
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

    protected LedgerEntry getPersistedLedgerEntry(LedgerEntry ledgerEntry) {
        return ledgerEntryRepository.findById(ledgerEntry.getId()).orElseThrow();
    }

    protected void assertPersistedLedgerEntryToMatchAllProperties(LedgerEntry expectedLedgerEntry) {
        assertLedgerEntryAllPropertiesEquals(expectedLedgerEntry, getPersistedLedgerEntry(expectedLedgerEntry));
    }

    protected void assertPersistedLedgerEntryToMatchUpdatableProperties(LedgerEntry expectedLedgerEntry) {
        assertLedgerEntryAllUpdatablePropertiesEquals(expectedLedgerEntry, getPersistedLedgerEntry(expectedLedgerEntry));
    }
}

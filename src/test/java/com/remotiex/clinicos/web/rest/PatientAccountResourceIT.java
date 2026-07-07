package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.PatientAccountAsserts.*;
import static com.remotiex.clinicos.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.repository.PatientAccountRepository;
import com.remotiex.clinicos.repository.search.PatientAccountSearchRepository;
import com.remotiex.clinicos.service.PatientAccountService;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import com.remotiex.clinicos.service.mapper.PatientAccountMapper;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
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
 * Integration tests for the {@link PatientAccountResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PatientAccountResourceIT {

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_BLOCKED = false;
    private static final Boolean UPDATED_IS_BLOCKED = true;

    private static final String DEFAULT_BLOCK_REASON = "AAAAAAAAAA";
    private static final String UPDATED_BLOCK_REASON = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/patient-accounts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/patient-accounts/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PatientAccountRepository patientAccountRepository;

    @Mock
    private PatientAccountRepository patientAccountRepositoryMock;

    @Autowired
    private PatientAccountMapper patientAccountMapper;

    @Mock
    private PatientAccountService patientAccountServiceMock;

    @Autowired
    private PatientAccountSearchRepository patientAccountSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPatientAccountMockMvc;

    private PatientAccount patientAccount;

    private PatientAccount insertedPatientAccount;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PatientAccount createEntity(EntityManager em) {
        PatientAccount patientAccount = new PatientAccount()
            .phone(DEFAULT_PHONE)
            .isBlocked(DEFAULT_IS_BLOCKED)
            .blockReason(DEFAULT_BLOCK_REASON);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        patientAccount.setClinic(clinic);
        return patientAccount;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PatientAccount createUpdatedEntity(EntityManager em) {
        PatientAccount updatedPatientAccount = new PatientAccount()
            .phone(UPDATED_PHONE)
            .isBlocked(UPDATED_IS_BLOCKED)
            .blockReason(UPDATED_BLOCK_REASON);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedPatientAccount.setClinic(clinic);
        return updatedPatientAccount;
    }

    @BeforeEach
    void initTest() {
        patientAccount = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPatientAccount != null) {
            patientAccountRepository.delete(insertedPatientAccount);
            patientAccountSearchRepository.delete(insertedPatientAccount);
            insertedPatientAccount = null;
        }
    }

    @Test
    @Transactional
    void createPatientAccount() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);
        var returnedPatientAccountDTO = om.readValue(
            restPatientAccountMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientAccountDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PatientAccountDTO.class
        );

        // Validate the PatientAccount in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPatientAccount = patientAccountMapper.toEntity(returnedPatientAccountDTO);
        assertPatientAccountUpdatableFieldsEquals(returnedPatientAccount, getPersistedPatientAccount(returnedPatientAccount));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedPatientAccount = returnedPatientAccount;
    }

    @Test
    @Transactional
    void createPatientAccountWithExistingId() throws Exception {
        // Create the PatientAccount with an existing ID
        patientAccount.setId(1L);
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPatientAccountMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientAccountDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPhoneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        // set the field null
        patientAccount.setPhone(null);

        // Create the PatientAccount, which fails.
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        restPatientAccountMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientAccountDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsBlockedIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        // set the field null
        patientAccount.setIsBlocked(null);

        // Create the PatientAccount, which fails.
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        restPatientAccountMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientAccountDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPatientAccounts() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientAccount.getId().intValue())))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].isBlocked").value(hasItem(DEFAULT_IS_BLOCKED)))
            .andExpect(jsonPath("$.[*].blockReason").value(hasItem(DEFAULT_BLOCK_REASON)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPatientAccountsWithEagerRelationshipsIsEnabled() throws Exception {
        when(patientAccountServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPatientAccountMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(patientAccountServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPatientAccountsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(patientAccountServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPatientAccountMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(patientAccountRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPatientAccount() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get the patientAccount
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL_ID, patientAccount.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(patientAccount.getId().intValue()))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.isBlocked").value(DEFAULT_IS_BLOCKED))
            .andExpect(jsonPath("$.blockReason").value(DEFAULT_BLOCK_REASON));
    }

    @Test
    @Transactional
    void getPatientAccountsByIdFiltering() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        Long id = patientAccount.getId();

        defaultPatientAccountFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPatientAccountFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPatientAccountFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where phone equals to
        defaultPatientAccountFiltering("phone.equals=" + DEFAULT_PHONE, "phone.equals=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where phone in
        defaultPatientAccountFiltering("phone.in=" + DEFAULT_PHONE + "," + UPDATED_PHONE, "phone.in=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where phone is not null
        defaultPatientAccountFiltering("phone.specified=true", "phone.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientAccountsByPhoneContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where phone contains
        defaultPatientAccountFiltering("phone.contains=" + DEFAULT_PHONE, "phone.contains=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where phone does not contain
        defaultPatientAccountFiltering("phone.doesNotContain=" + UPDATED_PHONE, "phone.doesNotContain=" + DEFAULT_PHONE);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByIsBlockedIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where isBlocked equals to
        defaultPatientAccountFiltering("isBlocked.equals=" + DEFAULT_IS_BLOCKED, "isBlocked.equals=" + UPDATED_IS_BLOCKED);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByIsBlockedIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where isBlocked in
        defaultPatientAccountFiltering(
            "isBlocked.in=" + DEFAULT_IS_BLOCKED + "," + UPDATED_IS_BLOCKED,
            "isBlocked.in=" + UPDATED_IS_BLOCKED
        );
    }

    @Test
    @Transactional
    void getAllPatientAccountsByIsBlockedIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where isBlocked is not null
        defaultPatientAccountFiltering("isBlocked.specified=true", "isBlocked.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientAccountsByBlockReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where blockReason equals to
        defaultPatientAccountFiltering("blockReason.equals=" + DEFAULT_BLOCK_REASON, "blockReason.equals=" + UPDATED_BLOCK_REASON);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByBlockReasonIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where blockReason in
        defaultPatientAccountFiltering(
            "blockReason.in=" + DEFAULT_BLOCK_REASON + "," + UPDATED_BLOCK_REASON,
            "blockReason.in=" + UPDATED_BLOCK_REASON
        );
    }

    @Test
    @Transactional
    void getAllPatientAccountsByBlockReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where blockReason is not null
        defaultPatientAccountFiltering("blockReason.specified=true", "blockReason.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientAccountsByBlockReasonContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where blockReason contains
        defaultPatientAccountFiltering("blockReason.contains=" + DEFAULT_BLOCK_REASON, "blockReason.contains=" + UPDATED_BLOCK_REASON);
    }

    @Test
    @Transactional
    void getAllPatientAccountsByBlockReasonNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        // Get all the patientAccountList where blockReason does not contain
        defaultPatientAccountFiltering(
            "blockReason.doesNotContain=" + UPDATED_BLOCK_REASON,
            "blockReason.doesNotContain=" + DEFAULT_BLOCK_REASON
        );
    }

    @Test
    @Transactional
    void getAllPatientAccountsByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            patientAccountRepository.saveAndFlush(patientAccount);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        patientAccount.setClinic(clinic);
        patientAccountRepository.saveAndFlush(patientAccount);
        Long clinicId = clinic.getId();
        // Get all the patientAccountList where clinic equals to clinicId
        defaultPatientAccountShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the patientAccountList where clinic equals to (clinicId + 1)
        defaultPatientAccountShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    private void defaultPatientAccountFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPatientAccountShouldBeFound(shouldBeFound);
        defaultPatientAccountShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPatientAccountShouldBeFound(String filter) throws Exception {
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientAccount.getId().intValue())))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].isBlocked").value(hasItem(DEFAULT_IS_BLOCKED)))
            .andExpect(jsonPath("$.[*].blockReason").value(hasItem(DEFAULT_BLOCK_REASON)));

        // Check, that the count call also returns 1
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPatientAccountShouldNotBeFound(String filter) throws Exception {
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPatientAccountMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPatientAccount() throws Exception {
        // Get the patientAccount
        restPatientAccountMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPatientAccount() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        patientAccountSearchRepository.save(patientAccount);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());

        // Update the patientAccount
        PatientAccount updatedPatientAccount = patientAccountRepository.findById(patientAccount.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPatientAccount are not directly saved in db
        em.detach(updatedPatientAccount);
        updatedPatientAccount.phone(UPDATED_PHONE).isBlocked(UPDATED_IS_BLOCKED).blockReason(UPDATED_BLOCK_REASON);
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(updatedPatientAccount);

        restPatientAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, patientAccountDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientAccountDTO))
            )
            .andExpect(status().isOk());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPatientAccountToMatchAllProperties(updatedPatientAccount);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PatientAccount> patientAccountSearchList = Streamable.of(patientAccountSearchRepository.findAll()).toList();
                PatientAccount testPatientAccountSearch = patientAccountSearchList.get(searchDatabaseSizeAfter - 1);

                assertPatientAccountAllPropertiesEquals(testPatientAccountSearch, updatedPatientAccount);
            });
    }

    @Test
    @Transactional
    void putNonExistingPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, patientAccountDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientAccountDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePatientAccountWithPatch() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the patientAccount using partial update
        PatientAccount partialUpdatedPatientAccount = new PatientAccount();
        partialUpdatedPatientAccount.setId(patientAccount.getId());

        restPatientAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPatientAccount.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPatientAccount))
            )
            .andExpect(status().isOk());

        // Validate the PatientAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPatientAccountUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPatientAccount, patientAccount),
            getPersistedPatientAccount(patientAccount)
        );
    }

    @Test
    @Transactional
    void fullUpdatePatientAccountWithPatch() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the patientAccount using partial update
        PatientAccount partialUpdatedPatientAccount = new PatientAccount();
        partialUpdatedPatientAccount.setId(patientAccount.getId());

        partialUpdatedPatientAccount.phone(UPDATED_PHONE).isBlocked(UPDATED_IS_BLOCKED).blockReason(UPDATED_BLOCK_REASON);

        restPatientAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPatientAccount.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPatientAccount))
            )
            .andExpect(status().isOk());

        // Validate the PatientAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPatientAccountUpdatableFieldsEquals(partialUpdatedPatientAccount, getPersistedPatientAccount(partialUpdatedPatientAccount));
    }

    @Test
    @Transactional
    void patchNonExistingPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, patientAccountDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(patientAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(patientAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPatientAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        patientAccount.setId(longCount.incrementAndGet());

        // Create the PatientAccount
        PatientAccountDTO patientAccountDTO = patientAccountMapper.toDto(patientAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientAccountMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(patientAccountDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PatientAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePatientAccount() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);
        patientAccountRepository.save(patientAccount);
        patientAccountSearchRepository.save(patientAccount);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the patientAccount
        restPatientAccountMockMvc
            .perform(delete(ENTITY_API_URL_ID, patientAccount.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPatientAccount() throws Exception {
        // Initialize the database
        insertedPatientAccount = patientAccountRepository.saveAndFlush(patientAccount);
        patientAccountSearchRepository.save(patientAccount);

        // Search the patientAccount
        restPatientAccountMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + patientAccount.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientAccount.getId().intValue())))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].isBlocked").value(hasItem(DEFAULT_IS_BLOCKED)))
            .andExpect(jsonPath("$.[*].blockReason").value(hasItem(DEFAULT_BLOCK_REASON)));
    }

    protected long getRepositoryCount() {
        return patientAccountRepository.count();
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

    protected PatientAccount getPersistedPatientAccount(PatientAccount patientAccount) {
        return patientAccountRepository.findById(patientAccount.getId()).orElseThrow();
    }

    protected void assertPersistedPatientAccountToMatchAllProperties(PatientAccount expectedPatientAccount) {
        assertPatientAccountAllPropertiesEquals(expectedPatientAccount, getPersistedPatientAccount(expectedPatientAccount));
    }

    protected void assertPersistedPatientAccountToMatchUpdatableProperties(PatientAccount expectedPatientAccount) {
        assertPatientAccountAllUpdatablePropertiesEquals(expectedPatientAccount, getPersistedPatientAccount(expectedPatientAccount));
    }
}

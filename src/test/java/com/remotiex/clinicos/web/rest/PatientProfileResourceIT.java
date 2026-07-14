package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.PatientProfileAsserts.*;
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
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.repository.PatientProfileRepository;
import com.remotiex.clinicos.repository.search.PatientProfileSearchRepository;
import com.remotiex.clinicos.service.PatientProfileService;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import com.remotiex.clinicos.service.mapper.PatientProfileMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link PatientProfileResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PatientProfileResourceIT {

    private static final String DEFAULT_FULL_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FULL_NAME = "BBBBBBBBBB";

    private static final Integer DEFAULT_BIRTH_YEAR = 1900;
    private static final Integer UPDATED_BIRTH_YEAR = 1901;
    private static final Integer SMALLER_BIRTH_YEAR = 1900 - 1;

    private static final String DEFAULT_GENDER = "AAAAAAAAAA";
    private static final String UPDATED_GENDER = "BBBBBBBBBB";

    private static final UUID DEFAULT_CLIENT_ID = UUID.randomUUID();
    private static final UUID UPDATED_CLIENT_ID = UUID.randomUUID();

    private static final String DEFAULT_FILE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_FILE_NUMBER = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/patient-profiles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/patient-profiles/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    @Mock
    private PatientProfileRepository patientProfileRepositoryMock;

    @Autowired
    private PatientProfileMapper patientProfileMapper;

    @Mock
    private PatientProfileService patientProfileServiceMock;

    @Autowired
    private PatientProfileSearchRepository patientProfileSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPatientProfileMockMvc;

    private PatientProfile patientProfile;

    private PatientProfile insertedPatientProfile;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PatientProfile createEntity(EntityManager em) {
        PatientProfile patientProfile = new PatientProfile()
            .fullName(DEFAULT_FULL_NAME)
            .birthYear(DEFAULT_BIRTH_YEAR)
            .gender(DEFAULT_GENDER)
            .clientId(DEFAULT_CLIENT_ID)
            .fileNumber(DEFAULT_FILE_NUMBER);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        patientProfile.setClinic(clinic);
        // Add required entity
        PatientAccount patientAccount;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            patientAccount = PatientAccountResourceIT.createEntity(em);
            em.persist(patientAccount);
            em.flush();
        } else {
            patientAccount = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        patientProfile.setAccount(patientAccount);
        return patientProfile;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PatientProfile createUpdatedEntity(EntityManager em) {
        PatientProfile updatedPatientProfile = new PatientProfile()
            .fullName(UPDATED_FULL_NAME)
            .birthYear(UPDATED_BIRTH_YEAR)
            .gender(UPDATED_GENDER)
            .clientId(UPDATED_CLIENT_ID)
            .fileNumber(UPDATED_FILE_NUMBER);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedPatientProfile.setClinic(clinic);
        // Add required entity
        PatientAccount patientAccount;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            patientAccount = PatientAccountResourceIT.createUpdatedEntity(em);
            em.persist(patientAccount);
            em.flush();
        } else {
            patientAccount = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        updatedPatientProfile.setAccount(patientAccount);
        return updatedPatientProfile;
    }

    @BeforeEach
    void initTest() {
        patientProfile = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPatientProfile != null) {
            patientProfileRepository.delete(insertedPatientProfile);
            patientProfileSearchRepository.delete(insertedPatientProfile);
            insertedPatientProfile = null;
        }
    }

    @Test
    @Transactional
    void createPatientProfile() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);
        var returnedPatientProfileDTO = om.readValue(
            restPatientProfileMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientProfileDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PatientProfileDTO.class
        );

        // Validate the PatientProfile in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPatientProfile = patientProfileMapper.toEntity(returnedPatientProfileDTO);
        assertPatientProfileUpdatableFieldsEquals(returnedPatientProfile, getPersistedPatientProfile(returnedPatientProfile));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedPatientProfile = returnedPatientProfile;
    }

    @Test
    @Transactional
    void createPatientProfileWithExistingId() throws Exception {
        // Create the PatientProfile with an existing ID
        patientProfile.setId(1L);
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPatientProfileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientProfileDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFullNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        // set the field null
        patientProfile.setFullName(null);

        // Create the PatientProfile, which fails.
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        restPatientProfileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientProfileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPatientProfiles() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].fullName").value(hasItem(DEFAULT_FULL_NAME)))
            .andExpect(jsonPath("$.[*].birthYear").value(hasItem(DEFAULT_BIRTH_YEAR)))
            .andExpect(jsonPath("$.[*].gender").value(hasItem(DEFAULT_GENDER)))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())))
            .andExpect(jsonPath("$.[*].fileNumber").value(hasItem(DEFAULT_FILE_NUMBER)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPatientProfilesWithEagerRelationshipsIsEnabled() throws Exception {
        when(patientProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPatientProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(patientProfileServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPatientProfilesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(patientProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPatientProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(patientProfileRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPatientProfile() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get the patientProfile
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL_ID, patientProfile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(patientProfile.getId().intValue()))
            .andExpect(jsonPath("$.fullName").value(DEFAULT_FULL_NAME))
            .andExpect(jsonPath("$.birthYear").value(DEFAULT_BIRTH_YEAR))
            .andExpect(jsonPath("$.gender").value(DEFAULT_GENDER))
            .andExpect(jsonPath("$.clientId").value(DEFAULT_CLIENT_ID.toString()))
            .andExpect(jsonPath("$.fileNumber").value(DEFAULT_FILE_NUMBER));
    }

    @Test
    @Transactional
    void getPatientProfilesByIdFiltering() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        Long id = patientProfile.getId();

        defaultPatientProfileFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPatientProfileFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPatientProfileFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFullNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fullName equals to
        defaultPatientProfileFiltering("fullName.equals=" + DEFAULT_FULL_NAME, "fullName.equals=" + UPDATED_FULL_NAME);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFullNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fullName in
        defaultPatientProfileFiltering("fullName.in=" + DEFAULT_FULL_NAME + "," + UPDATED_FULL_NAME, "fullName.in=" + UPDATED_FULL_NAME);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFullNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fullName is not null
        defaultPatientProfileFiltering("fullName.specified=true", "fullName.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFullNameContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fullName contains
        defaultPatientProfileFiltering("fullName.contains=" + DEFAULT_FULL_NAME, "fullName.contains=" + UPDATED_FULL_NAME);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFullNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fullName does not contain
        defaultPatientProfileFiltering("fullName.doesNotContain=" + UPDATED_FULL_NAME, "fullName.doesNotContain=" + DEFAULT_FULL_NAME);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear equals to
        defaultPatientProfileFiltering("birthYear.equals=" + DEFAULT_BIRTH_YEAR, "birthYear.equals=" + UPDATED_BIRTH_YEAR);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear in
        defaultPatientProfileFiltering(
            "birthYear.in=" + DEFAULT_BIRTH_YEAR + "," + UPDATED_BIRTH_YEAR,
            "birthYear.in=" + UPDATED_BIRTH_YEAR
        );
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear is not null
        defaultPatientProfileFiltering("birthYear.specified=true", "birthYear.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear is greater than or equal to
        defaultPatientProfileFiltering(
            "birthYear.greaterThanOrEqual=" + DEFAULT_BIRTH_YEAR,
            "birthYear.greaterThanOrEqual=" + (DEFAULT_BIRTH_YEAR + 1)
        );
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear is less than or equal to
        defaultPatientProfileFiltering(
            "birthYear.lessThanOrEqual=" + DEFAULT_BIRTH_YEAR,
            "birthYear.lessThanOrEqual=" + SMALLER_BIRTH_YEAR
        );
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear is less than
        defaultPatientProfileFiltering("birthYear.lessThan=" + (DEFAULT_BIRTH_YEAR + 1), "birthYear.lessThan=" + DEFAULT_BIRTH_YEAR);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByBirthYearIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where birthYear is greater than
        defaultPatientProfileFiltering("birthYear.greaterThan=" + SMALLER_BIRTH_YEAR, "birthYear.greaterThan=" + DEFAULT_BIRTH_YEAR);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByGenderIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where gender equals to
        defaultPatientProfileFiltering("gender.equals=" + DEFAULT_GENDER, "gender.equals=" + UPDATED_GENDER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByGenderIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where gender in
        defaultPatientProfileFiltering("gender.in=" + DEFAULT_GENDER + "," + UPDATED_GENDER, "gender.in=" + UPDATED_GENDER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByGenderIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where gender is not null
        defaultPatientProfileFiltering("gender.specified=true", "gender.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientProfilesByGenderContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where gender contains
        defaultPatientProfileFiltering("gender.contains=" + DEFAULT_GENDER, "gender.contains=" + UPDATED_GENDER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByGenderNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where gender does not contain
        defaultPatientProfileFiltering("gender.doesNotContain=" + UPDATED_GENDER, "gender.doesNotContain=" + DEFAULT_GENDER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByClientIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where clientId equals to
        defaultPatientProfileFiltering("clientId.equals=" + DEFAULT_CLIENT_ID, "clientId.equals=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByClientIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where clientId in
        defaultPatientProfileFiltering("clientId.in=" + DEFAULT_CLIENT_ID + "," + UPDATED_CLIENT_ID, "clientId.in=" + UPDATED_CLIENT_ID);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByClientIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where clientId is not null
        defaultPatientProfileFiltering("clientId.specified=true", "clientId.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFileNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fileNumber equals to
        defaultPatientProfileFiltering("fileNumber.equals=" + DEFAULT_FILE_NUMBER, "fileNumber.equals=" + UPDATED_FILE_NUMBER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFileNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fileNumber in
        defaultPatientProfileFiltering(
            "fileNumber.in=" + DEFAULT_FILE_NUMBER + "," + UPDATED_FILE_NUMBER,
            "fileNumber.in=" + UPDATED_FILE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFileNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fileNumber is not null
        defaultPatientProfileFiltering("fileNumber.specified=true", "fileNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFileNumberContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fileNumber contains
        defaultPatientProfileFiltering("fileNumber.contains=" + DEFAULT_FILE_NUMBER, "fileNumber.contains=" + UPDATED_FILE_NUMBER);
    }

    @Test
    @Transactional
    void getAllPatientProfilesByFileNumberNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        // Get all the patientProfileList where fileNumber does not contain
        defaultPatientProfileFiltering(
            "fileNumber.doesNotContain=" + UPDATED_FILE_NUMBER,
            "fileNumber.doesNotContain=" + DEFAULT_FILE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllPatientProfilesByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            patientProfileRepository.saveAndFlush(patientProfile);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        patientProfile.setClinic(clinic);
        patientProfileRepository.saveAndFlush(patientProfile);
        Long clinicId = clinic.getId();
        // Get all the patientProfileList where clinic equals to clinicId
        defaultPatientProfileShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the patientProfileList where clinic equals to (clinicId + 1)
        defaultPatientProfileShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllPatientProfilesByAccountIsEqualToSomething() throws Exception {
        PatientAccount account;
        if (TestUtil.findAll(em, PatientAccount.class).isEmpty()) {
            patientProfileRepository.saveAndFlush(patientProfile);
            account = PatientAccountResourceIT.createEntity(em);
        } else {
            account = TestUtil.findAll(em, PatientAccount.class).get(0);
        }
        em.persist(account);
        em.flush();
        patientProfile.setAccount(account);
        patientProfileRepository.saveAndFlush(patientProfile);
        Long accountId = account.getId();
        // Get all the patientProfileList where account equals to accountId
        defaultPatientProfileShouldBeFound("accountId.equals=" + accountId);

        // Get all the patientProfileList where account equals to (accountId + 1)
        defaultPatientProfileShouldNotBeFound("accountId.equals=" + (accountId + 1));
    }

    private void defaultPatientProfileFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPatientProfileShouldBeFound(shouldBeFound);
        defaultPatientProfileShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPatientProfileShouldBeFound(String filter) throws Exception {
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].fullName").value(hasItem(DEFAULT_FULL_NAME)))
            .andExpect(jsonPath("$.[*].birthYear").value(hasItem(DEFAULT_BIRTH_YEAR)))
            .andExpect(jsonPath("$.[*].gender").value(hasItem(DEFAULT_GENDER)))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())))
            .andExpect(jsonPath("$.[*].fileNumber").value(hasItem(DEFAULT_FILE_NUMBER)));

        // Check, that the count call also returns 1
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPatientProfileShouldNotBeFound(String filter) throws Exception {
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPatientProfileMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPatientProfile() throws Exception {
        // Get the patientProfile
        restPatientProfileMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPatientProfile() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        patientProfileSearchRepository.save(patientProfile);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());

        // Update the patientProfile
        PatientProfile updatedPatientProfile = patientProfileRepository.findById(patientProfile.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPatientProfile are not directly saved in db
        em.detach(updatedPatientProfile);
        updatedPatientProfile
            .fullName(UPDATED_FULL_NAME)
            .birthYear(UPDATED_BIRTH_YEAR)
            .gender(UPDATED_GENDER)
            .clientId(UPDATED_CLIENT_ID)
            .fileNumber(UPDATED_FILE_NUMBER);
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(updatedPatientProfile);

        restPatientProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, patientProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientProfileDTO))
            )
            .andExpect(status().isOk());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPatientProfileToMatchAllProperties(updatedPatientProfile);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PatientProfile> patientProfileSearchList = Streamable.of(patientProfileSearchRepository.findAll()).toList();
                PatientProfile testPatientProfileSearch = patientProfileSearchList.get(searchDatabaseSizeAfter - 1);

                assertPatientProfileAllPropertiesEquals(testPatientProfileSearch, updatedPatientProfile);
            });
    }

    @Test
    @Transactional
    void putNonExistingPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, patientProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(patientProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(patientProfileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePatientProfileWithPatch() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the patientProfile using partial update
        PatientProfile partialUpdatedPatientProfile = new PatientProfile();
        partialUpdatedPatientProfile.setId(patientProfile.getId());

        partialUpdatedPatientProfile.fullName(UPDATED_FULL_NAME).gender(UPDATED_GENDER).fileNumber(UPDATED_FILE_NUMBER);

        restPatientProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPatientProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPatientProfile))
            )
            .andExpect(status().isOk());

        // Validate the PatientProfile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPatientProfileUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPatientProfile, patientProfile),
            getPersistedPatientProfile(patientProfile)
        );
    }

    @Test
    @Transactional
    void fullUpdatePatientProfileWithPatch() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the patientProfile using partial update
        PatientProfile partialUpdatedPatientProfile = new PatientProfile();
        partialUpdatedPatientProfile.setId(patientProfile.getId());

        partialUpdatedPatientProfile
            .fullName(UPDATED_FULL_NAME)
            .birthYear(UPDATED_BIRTH_YEAR)
            .gender(UPDATED_GENDER)
            .clientId(UPDATED_CLIENT_ID)
            .fileNumber(UPDATED_FILE_NUMBER);

        restPatientProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPatientProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPatientProfile))
            )
            .andExpect(status().isOk());

        // Validate the PatientProfile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPatientProfileUpdatableFieldsEquals(partialUpdatedPatientProfile, getPersistedPatientProfile(partialUpdatedPatientProfile));
    }

    @Test
    @Transactional
    void patchNonExistingPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, patientProfileDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(patientProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(patientProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPatientProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        patientProfile.setId(longCount.incrementAndGet());

        // Create the PatientProfile
        PatientProfileDTO patientProfileDTO = patientProfileMapper.toDto(patientProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPatientProfileMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(patientProfileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PatientProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePatientProfile() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);
        patientProfileRepository.save(patientProfile);
        patientProfileSearchRepository.save(patientProfile);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the patientProfile
        restPatientProfileMockMvc
            .perform(delete(ENTITY_API_URL_ID, patientProfile.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(patientProfileSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPatientProfile() throws Exception {
        // Initialize the database
        insertedPatientProfile = patientProfileRepository.saveAndFlush(patientProfile);
        patientProfileSearchRepository.save(patientProfile);

        // Search the patientProfile
        restPatientProfileMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + patientProfile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(patientProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].fullName").value(hasItem(DEFAULT_FULL_NAME)))
            .andExpect(jsonPath("$.[*].birthYear").value(hasItem(DEFAULT_BIRTH_YEAR)))
            .andExpect(jsonPath("$.[*].gender").value(hasItem(DEFAULT_GENDER)))
            .andExpect(jsonPath("$.[*].clientId").value(hasItem(DEFAULT_CLIENT_ID.toString())))
            .andExpect(jsonPath("$.[*].fileNumber").value(hasItem(DEFAULT_FILE_NUMBER)));
    }

    protected long getRepositoryCount() {
        return patientProfileRepository.count();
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

    protected PatientProfile getPersistedPatientProfile(PatientProfile patientProfile) {
        return patientProfileRepository.findById(patientProfile.getId()).orElseThrow();
    }

    protected void assertPersistedPatientProfileToMatchAllProperties(PatientProfile expectedPatientProfile) {
        assertPatientProfileAllPropertiesEquals(expectedPatientProfile, getPersistedPatientProfile(expectedPatientProfile));
    }

    protected void assertPersistedPatientProfileToMatchUpdatableProperties(PatientProfile expectedPatientProfile) {
        assertPatientProfileAllUpdatablePropertiesEquals(expectedPatientProfile, getPersistedPatientProfile(expectedPatientProfile));
    }
}

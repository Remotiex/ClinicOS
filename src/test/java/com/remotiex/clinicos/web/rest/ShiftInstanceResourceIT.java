package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ShiftInstanceAsserts.*;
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
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.ShiftStatus;
import com.remotiex.clinicos.repository.ShiftInstanceRepository;
import com.remotiex.clinicos.repository.search.ShiftInstanceSearchRepository;
import com.remotiex.clinicos.service.ShiftInstanceService;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import com.remotiex.clinicos.service.mapper.ShiftInstanceMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link ShiftInstanceResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ShiftInstanceResourceIT {

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_START_TIME = "AAAAA";
    private static final String UPDATED_START_TIME = "BBBBB";

    private static final String DEFAULT_END_TIME = "AAAAA";
    private static final String UPDATED_END_TIME = "BBBBB";

    private static final Integer DEFAULT_CAPACITY = 0;
    private static final Integer UPDATED_CAPACITY = 1;
    private static final Integer SMALLER_CAPACITY = 0 - 1;

    private static final ShiftStatus DEFAULT_STATUS = ShiftStatus.SCHEDULED;
    private static final ShiftStatus UPDATED_STATUS = ShiftStatus.OPEN;

    private static final Integer DEFAULT_NEXT_QUEUE_NUMBER = 1;
    private static final Integer UPDATED_NEXT_QUEUE_NUMBER = 2;
    private static final Integer SMALLER_NEXT_QUEUE_NUMBER = 1 - 1;

    private static final String ENTITY_API_URL = "/api/shift-instances";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/shift-instances/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ShiftInstanceRepository shiftInstanceRepository;

    @Mock
    private ShiftInstanceRepository shiftInstanceRepositoryMock;

    @Autowired
    private ShiftInstanceMapper shiftInstanceMapper;

    @Mock
    private ShiftInstanceService shiftInstanceServiceMock;

    @Autowired
    private ShiftInstanceSearchRepository shiftInstanceSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShiftInstanceMockMvc;

    private ShiftInstance shiftInstance;

    private ShiftInstance insertedShiftInstance;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShiftInstance createEntity(EntityManager em) {
        ShiftInstance shiftInstance = new ShiftInstance()
            .date(DEFAULT_DATE)
            .startTime(DEFAULT_START_TIME)
            .endTime(DEFAULT_END_TIME)
            .capacity(DEFAULT_CAPACITY)
            .status(DEFAULT_STATUS)
            .nextQueueNumber(DEFAULT_NEXT_QUEUE_NUMBER);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        shiftInstance.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        shiftInstance.setDoctorMember(clinicMember);
        return shiftInstance;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShiftInstance createUpdatedEntity(EntityManager em) {
        ShiftInstance updatedShiftInstance = new ShiftInstance()
            .date(UPDATED_DATE)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .status(UPDATED_STATUS)
            .nextQueueNumber(UPDATED_NEXT_QUEUE_NUMBER);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedShiftInstance.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createUpdatedEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        updatedShiftInstance.setDoctorMember(clinicMember);
        return updatedShiftInstance;
    }

    @BeforeEach
    void initTest() {
        shiftInstance = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedShiftInstance != null) {
            shiftInstanceRepository.delete(insertedShiftInstance);
            shiftInstanceSearchRepository.delete(insertedShiftInstance);
            insertedShiftInstance = null;
        }
    }

    @Test
    @Transactional
    void createShiftInstance() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);
        var returnedShiftInstanceDTO = om.readValue(
            restShiftInstanceMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ShiftInstanceDTO.class
        );

        // Validate the ShiftInstance in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedShiftInstance = shiftInstanceMapper.toEntity(returnedShiftInstanceDTO);
        assertShiftInstanceUpdatableFieldsEquals(returnedShiftInstance, getPersistedShiftInstance(returnedShiftInstance));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedShiftInstance = returnedShiftInstance;
    }

    @Test
    @Transactional
    void createShiftInstanceWithExistingId() throws Exception {
        // Create the ShiftInstance with an existing ID
        shiftInstance.setId(1L);
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setDate(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStartTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setStartTime(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEndTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setEndTime(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCapacityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setCapacity(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setStatus(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNextQueueNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        // set the field null
        shiftInstance.setNextQueueNumber(null);

        // Create the ShiftInstance, which fails.
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        restShiftInstanceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShiftInstances() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shiftInstance.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME)))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME)))
            .andExpect(jsonPath("$.[*].capacity").value(hasItem(DEFAULT_CAPACITY)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].nextQueueNumber").value(hasItem(DEFAULT_NEXT_QUEUE_NUMBER)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShiftInstancesWithEagerRelationshipsIsEnabled() throws Exception {
        when(shiftInstanceServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restShiftInstanceMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(shiftInstanceServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShiftInstancesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(shiftInstanceServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restShiftInstanceMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(shiftInstanceRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getShiftInstance() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get the shiftInstance
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL_ID, shiftInstance.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shiftInstance.getId().intValue()))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.startTime").value(DEFAULT_START_TIME))
            .andExpect(jsonPath("$.endTime").value(DEFAULT_END_TIME))
            .andExpect(jsonPath("$.capacity").value(DEFAULT_CAPACITY))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.nextQueueNumber").value(DEFAULT_NEXT_QUEUE_NUMBER));
    }

    @Test
    @Transactional
    void getShiftInstancesByIdFiltering() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        Long id = shiftInstance.getId();

        defaultShiftInstanceFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultShiftInstanceFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultShiftInstanceFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date equals to
        defaultShiftInstanceFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date in
        defaultShiftInstanceFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date is not null
        defaultShiftInstanceFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date is greater than or equal to
        defaultShiftInstanceFiltering("date.greaterThanOrEqual=" + DEFAULT_DATE, "date.greaterThanOrEqual=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date is less than or equal to
        defaultShiftInstanceFiltering("date.lessThanOrEqual=" + DEFAULT_DATE, "date.lessThanOrEqual=" + SMALLER_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date is less than
        defaultShiftInstanceFiltering("date.lessThan=" + UPDATED_DATE, "date.lessThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where date is greater than
        defaultShiftInstanceFiltering("date.greaterThan=" + SMALLER_DATE, "date.greaterThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStartTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where startTime equals to
        defaultShiftInstanceFiltering("startTime.equals=" + DEFAULT_START_TIME, "startTime.equals=" + UPDATED_START_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStartTimeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where startTime in
        defaultShiftInstanceFiltering(
            "startTime.in=" + DEFAULT_START_TIME + "," + UPDATED_START_TIME,
            "startTime.in=" + UPDATED_START_TIME
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStartTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where startTime is not null
        defaultShiftInstanceFiltering("startTime.specified=true", "startTime.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStartTimeContainsSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where startTime contains
        defaultShiftInstanceFiltering("startTime.contains=" + DEFAULT_START_TIME, "startTime.contains=" + UPDATED_START_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStartTimeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where startTime does not contain
        defaultShiftInstanceFiltering("startTime.doesNotContain=" + UPDATED_START_TIME, "startTime.doesNotContain=" + DEFAULT_START_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByEndTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where endTime equals to
        defaultShiftInstanceFiltering("endTime.equals=" + DEFAULT_END_TIME, "endTime.equals=" + UPDATED_END_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByEndTimeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where endTime in
        defaultShiftInstanceFiltering("endTime.in=" + DEFAULT_END_TIME + "," + UPDATED_END_TIME, "endTime.in=" + UPDATED_END_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByEndTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where endTime is not null
        defaultShiftInstanceFiltering("endTime.specified=true", "endTime.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByEndTimeContainsSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where endTime contains
        defaultShiftInstanceFiltering("endTime.contains=" + DEFAULT_END_TIME, "endTime.contains=" + UPDATED_END_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByEndTimeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where endTime does not contain
        defaultShiftInstanceFiltering("endTime.doesNotContain=" + UPDATED_END_TIME, "endTime.doesNotContain=" + DEFAULT_END_TIME);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity equals to
        defaultShiftInstanceFiltering("capacity.equals=" + DEFAULT_CAPACITY, "capacity.equals=" + UPDATED_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity in
        defaultShiftInstanceFiltering("capacity.in=" + DEFAULT_CAPACITY + "," + UPDATED_CAPACITY, "capacity.in=" + UPDATED_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity is not null
        defaultShiftInstanceFiltering("capacity.specified=true", "capacity.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity is greater than or equal to
        defaultShiftInstanceFiltering("capacity.greaterThanOrEqual=" + DEFAULT_CAPACITY, "capacity.greaterThanOrEqual=" + UPDATED_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity is less than or equal to
        defaultShiftInstanceFiltering("capacity.lessThanOrEqual=" + DEFAULT_CAPACITY, "capacity.lessThanOrEqual=" + SMALLER_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity is less than
        defaultShiftInstanceFiltering("capacity.lessThan=" + UPDATED_CAPACITY, "capacity.lessThan=" + DEFAULT_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByCapacityIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where capacity is greater than
        defaultShiftInstanceFiltering("capacity.greaterThan=" + SMALLER_CAPACITY, "capacity.greaterThan=" + DEFAULT_CAPACITY);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where status equals to
        defaultShiftInstanceFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where status in
        defaultShiftInstanceFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllShiftInstancesByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where status is not null
        defaultShiftInstanceFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber equals to
        defaultShiftInstanceFiltering(
            "nextQueueNumber.equals=" + DEFAULT_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.equals=" + UPDATED_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber in
        defaultShiftInstanceFiltering(
            "nextQueueNumber.in=" + DEFAULT_NEXT_QUEUE_NUMBER + "," + UPDATED_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.in=" + UPDATED_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber is not null
        defaultShiftInstanceFiltering("nextQueueNumber.specified=true", "nextQueueNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber is greater than or equal to
        defaultShiftInstanceFiltering(
            "nextQueueNumber.greaterThanOrEqual=" + DEFAULT_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.greaterThanOrEqual=" + UPDATED_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber is less than or equal to
        defaultShiftInstanceFiltering(
            "nextQueueNumber.lessThanOrEqual=" + DEFAULT_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.lessThanOrEqual=" + SMALLER_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber is less than
        defaultShiftInstanceFiltering(
            "nextQueueNumber.lessThan=" + UPDATED_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.lessThan=" + DEFAULT_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByNextQueueNumberIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        // Get all the shiftInstanceList where nextQueueNumber is greater than
        defaultShiftInstanceFiltering(
            "nextQueueNumber.greaterThan=" + SMALLER_NEXT_QUEUE_NUMBER,
            "nextQueueNumber.greaterThan=" + DEFAULT_NEXT_QUEUE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllShiftInstancesByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            shiftInstanceRepository.saveAndFlush(shiftInstance);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        shiftInstance.setClinic(clinic);
        shiftInstanceRepository.saveAndFlush(shiftInstance);
        Long clinicId = clinic.getId();
        // Get all the shiftInstanceList where clinic equals to clinicId
        defaultShiftInstanceShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the shiftInstanceList where clinic equals to (clinicId + 1)
        defaultShiftInstanceShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllShiftInstancesByTemplateIsEqualToSomething() throws Exception {
        ShiftTemplate template;
        if (TestUtil.findAll(em, ShiftTemplate.class).isEmpty()) {
            shiftInstanceRepository.saveAndFlush(shiftInstance);
            template = ShiftTemplateResourceIT.createEntity(em);
        } else {
            template = TestUtil.findAll(em, ShiftTemplate.class).get(0);
        }
        em.persist(template);
        em.flush();
        shiftInstance.setTemplate(template);
        shiftInstanceRepository.saveAndFlush(shiftInstance);
        Long templateId = template.getId();
        // Get all the shiftInstanceList where template equals to templateId
        defaultShiftInstanceShouldBeFound("templateId.equals=" + templateId);

        // Get all the shiftInstanceList where template equals to (templateId + 1)
        defaultShiftInstanceShouldNotBeFound("templateId.equals=" + (templateId + 1));
    }

    @Test
    @Transactional
    void getAllShiftInstancesByDoctorMemberIsEqualToSomething() throws Exception {
        ClinicMember doctorMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            shiftInstanceRepository.saveAndFlush(shiftInstance);
            doctorMember = ClinicMemberResourceIT.createEntity(em);
        } else {
            doctorMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        em.persist(doctorMember);
        em.flush();
        shiftInstance.setDoctorMember(doctorMember);
        shiftInstanceRepository.saveAndFlush(shiftInstance);
        Long doctorMemberId = doctorMember.getId();
        // Get all the shiftInstanceList where doctorMember equals to doctorMemberId
        defaultShiftInstanceShouldBeFound("doctorMemberId.equals=" + doctorMemberId);

        // Get all the shiftInstanceList where doctorMember equals to (doctorMemberId + 1)
        defaultShiftInstanceShouldNotBeFound("doctorMemberId.equals=" + (doctorMemberId + 1));
    }

    @Test
    @Transactional
    void getAllShiftInstancesBySubstituteMemberIsEqualToSomething() throws Exception {
        ClinicMember substituteMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            shiftInstanceRepository.saveAndFlush(shiftInstance);
            substituteMember = ClinicMemberResourceIT.createEntity(em);
        } else {
            substituteMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        em.persist(substituteMember);
        em.flush();
        shiftInstance.setSubstituteMember(substituteMember);
        shiftInstanceRepository.saveAndFlush(shiftInstance);
        Long substituteMemberId = substituteMember.getId();
        // Get all the shiftInstanceList where substituteMember equals to substituteMemberId
        defaultShiftInstanceShouldBeFound("substituteMemberId.equals=" + substituteMemberId);

        // Get all the shiftInstanceList where substituteMember equals to (substituteMemberId + 1)
        defaultShiftInstanceShouldNotBeFound("substituteMemberId.equals=" + (substituteMemberId + 1));
    }

    private void defaultShiftInstanceFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultShiftInstanceShouldBeFound(shouldBeFound);
        defaultShiftInstanceShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultShiftInstanceShouldBeFound(String filter) throws Exception {
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shiftInstance.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME)))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME)))
            .andExpect(jsonPath("$.[*].capacity").value(hasItem(DEFAULT_CAPACITY)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].nextQueueNumber").value(hasItem(DEFAULT_NEXT_QUEUE_NUMBER)));

        // Check, that the count call also returns 1
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultShiftInstanceShouldNotBeFound(String filter) throws Exception {
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restShiftInstanceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingShiftInstance() throws Exception {
        // Get the shiftInstance
        restShiftInstanceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShiftInstance() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        shiftInstanceSearchRepository.save(shiftInstance);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());

        // Update the shiftInstance
        ShiftInstance updatedShiftInstance = shiftInstanceRepository.findById(shiftInstance.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedShiftInstance are not directly saved in db
        em.detach(updatedShiftInstance);
        updatedShiftInstance
            .date(UPDATED_DATE)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .status(UPDATED_STATUS)
            .nextQueueNumber(UPDATED_NEXT_QUEUE_NUMBER);
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(updatedShiftInstance);

        restShiftInstanceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shiftInstanceDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftInstanceDTO))
            )
            .andExpect(status().isOk());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedShiftInstanceToMatchAllProperties(updatedShiftInstance);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ShiftInstance> shiftInstanceSearchList = Streamable.of(shiftInstanceSearchRepository.findAll()).toList();
                ShiftInstance testShiftInstanceSearch = shiftInstanceSearchList.get(searchDatabaseSizeAfter - 1);

                assertShiftInstanceAllPropertiesEquals(testShiftInstanceSearch, updatedShiftInstance);
            });
    }

    @Test
    @Transactional
    void putNonExistingShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shiftInstanceDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftInstanceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftInstanceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShiftInstanceWithPatch() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shiftInstance using partial update
        ShiftInstance partialUpdatedShiftInstance = new ShiftInstance();
        partialUpdatedShiftInstance.setId(shiftInstance.getId());

        partialUpdatedShiftInstance.date(UPDATED_DATE).startTime(UPDATED_START_TIME).capacity(UPDATED_CAPACITY);

        restShiftInstanceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShiftInstance.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedShiftInstance))
            )
            .andExpect(status().isOk());

        // Validate the ShiftInstance in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShiftInstanceUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedShiftInstance, shiftInstance),
            getPersistedShiftInstance(shiftInstance)
        );
    }

    @Test
    @Transactional
    void fullUpdateShiftInstanceWithPatch() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shiftInstance using partial update
        ShiftInstance partialUpdatedShiftInstance = new ShiftInstance();
        partialUpdatedShiftInstance.setId(shiftInstance.getId());

        partialUpdatedShiftInstance
            .date(UPDATED_DATE)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .status(UPDATED_STATUS)
            .nextQueueNumber(UPDATED_NEXT_QUEUE_NUMBER);

        restShiftInstanceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShiftInstance.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedShiftInstance))
            )
            .andExpect(status().isOk());

        // Validate the ShiftInstance in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShiftInstanceUpdatableFieldsEquals(partialUpdatedShiftInstance, getPersistedShiftInstance(partialUpdatedShiftInstance));
    }

    @Test
    @Transactional
    void patchNonExistingShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shiftInstanceDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(shiftInstanceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(shiftInstanceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShiftInstance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        shiftInstance.setId(longCount.incrementAndGet());

        // Create the ShiftInstance
        ShiftInstanceDTO shiftInstanceDTO = shiftInstanceMapper.toDto(shiftInstance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftInstanceMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(shiftInstanceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShiftInstance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShiftInstance() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);
        shiftInstanceRepository.save(shiftInstance);
        shiftInstanceSearchRepository.save(shiftInstance);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shiftInstance
        restShiftInstanceMockMvc
            .perform(delete(ENTITY_API_URL_ID, shiftInstance.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftInstanceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShiftInstance() throws Exception {
        // Initialize the database
        insertedShiftInstance = shiftInstanceRepository.saveAndFlush(shiftInstance);
        shiftInstanceSearchRepository.save(shiftInstance);

        // Search the shiftInstance
        restShiftInstanceMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shiftInstance.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shiftInstance.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME)))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME)))
            .andExpect(jsonPath("$.[*].capacity").value(hasItem(DEFAULT_CAPACITY)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].nextQueueNumber").value(hasItem(DEFAULT_NEXT_QUEUE_NUMBER)));
    }

    protected long getRepositoryCount() {
        return shiftInstanceRepository.count();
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

    protected ShiftInstance getPersistedShiftInstance(ShiftInstance shiftInstance) {
        return shiftInstanceRepository.findById(shiftInstance.getId()).orElseThrow();
    }

    protected void assertPersistedShiftInstanceToMatchAllProperties(ShiftInstance expectedShiftInstance) {
        assertShiftInstanceAllPropertiesEquals(expectedShiftInstance, getPersistedShiftInstance(expectedShiftInstance));
    }

    protected void assertPersistedShiftInstanceToMatchUpdatableProperties(ShiftInstance expectedShiftInstance) {
        assertShiftInstanceAllUpdatablePropertiesEquals(expectedShiftInstance, getPersistedShiftInstance(expectedShiftInstance));
    }
}

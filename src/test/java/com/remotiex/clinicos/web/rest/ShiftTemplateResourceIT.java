package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ShiftTemplateAsserts.*;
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
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.domain.enumeration.BookingMode;
import com.remotiex.clinicos.repository.ShiftTemplateRepository;
import com.remotiex.clinicos.repository.search.ShiftTemplateSearchRepository;
import com.remotiex.clinicos.service.ShiftTemplateService;
import com.remotiex.clinicos.service.dto.ShiftTemplateDTO;
import com.remotiex.clinicos.service.mapper.ShiftTemplateMapper;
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
 * Integration tests for the {@link ShiftTemplateResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ShiftTemplateResourceIT {

    private static final Integer DEFAULT_WEEKDAY = 0;
    private static final Integer UPDATED_WEEKDAY = 1;

    private static final String DEFAULT_START_TIME = "AAAAA";
    private static final String UPDATED_START_TIME = "BBBBB";

    private static final String DEFAULT_END_TIME = "AAAAA";
    private static final String UPDATED_END_TIME = "BBBBB";

    private static final Integer DEFAULT_CAPACITY = 1;
    private static final Integer UPDATED_CAPACITY = 2;

    private static final BookingMode DEFAULT_BOOKING_MODE = BookingMode.NUMBER;
    private static final BookingMode UPDATED_BOOKING_MODE = BookingMode.SLOTS;

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/shift-templates";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/shift-templates/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ShiftTemplateRepository shiftTemplateRepository;

    @Mock
    private ShiftTemplateRepository shiftTemplateRepositoryMock;

    @Autowired
    private ShiftTemplateMapper shiftTemplateMapper;

    @Mock
    private ShiftTemplateService shiftTemplateServiceMock;

    @Autowired
    private ShiftTemplateSearchRepository shiftTemplateSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restShiftTemplateMockMvc;

    private ShiftTemplate shiftTemplate;

    private ShiftTemplate insertedShiftTemplate;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShiftTemplate createEntity(EntityManager em) {
        ShiftTemplate shiftTemplate = new ShiftTemplate()
            .weekday(DEFAULT_WEEKDAY)
            .startTime(DEFAULT_START_TIME)
            .endTime(DEFAULT_END_TIME)
            .capacity(DEFAULT_CAPACITY)
            .bookingMode(DEFAULT_BOOKING_MODE)
            .active(DEFAULT_ACTIVE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        shiftTemplate.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        shiftTemplate.setDoctorMember(clinicMember);
        return shiftTemplate;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShiftTemplate createUpdatedEntity(EntityManager em) {
        ShiftTemplate updatedShiftTemplate = new ShiftTemplate()
            .weekday(UPDATED_WEEKDAY)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .bookingMode(UPDATED_BOOKING_MODE)
            .active(UPDATED_ACTIVE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedShiftTemplate.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createUpdatedEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        updatedShiftTemplate.setDoctorMember(clinicMember);
        return updatedShiftTemplate;
    }

    @BeforeEach
    void initTest() {
        shiftTemplate = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedShiftTemplate != null) {
            shiftTemplateRepository.delete(insertedShiftTemplate);
            shiftTemplateSearchRepository.delete(insertedShiftTemplate);
            insertedShiftTemplate = null;
        }
    }

    @Test
    @Transactional
    void createShiftTemplate() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);
        var returnedShiftTemplateDTO = om.readValue(
            restShiftTemplateMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ShiftTemplateDTO.class
        );

        // Validate the ShiftTemplate in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedShiftTemplate = shiftTemplateMapper.toEntity(returnedShiftTemplateDTO);
        assertShiftTemplateUpdatableFieldsEquals(returnedShiftTemplate, getPersistedShiftTemplate(returnedShiftTemplate));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedShiftTemplate = returnedShiftTemplate;
    }

    @Test
    @Transactional
    void createShiftTemplateWithExistingId() throws Exception {
        // Create the ShiftTemplate with an existing ID
        shiftTemplate.setId(1L);
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkWeekdayIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setWeekday(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStartTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setStartTime(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEndTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setEndTime(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCapacityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setCapacity(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkBookingModeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setBookingMode(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        // set the field null
        shiftTemplate.setActive(null);

        // Create the ShiftTemplate, which fails.
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        restShiftTemplateMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllShiftTemplates() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);

        // Get all the shiftTemplateList
        restShiftTemplateMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shiftTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].weekday").value(hasItem(DEFAULT_WEEKDAY)))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME)))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME)))
            .andExpect(jsonPath("$.[*].capacity").value(hasItem(DEFAULT_CAPACITY)))
            .andExpect(jsonPath("$.[*].bookingMode").value(hasItem(DEFAULT_BOOKING_MODE.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShiftTemplatesWithEagerRelationshipsIsEnabled() throws Exception {
        when(shiftTemplateServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restShiftTemplateMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(shiftTemplateServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShiftTemplatesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(shiftTemplateServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restShiftTemplateMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(shiftTemplateRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getShiftTemplate() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);

        // Get the shiftTemplate
        restShiftTemplateMockMvc
            .perform(get(ENTITY_API_URL_ID, shiftTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(shiftTemplate.getId().intValue()))
            .andExpect(jsonPath("$.weekday").value(DEFAULT_WEEKDAY))
            .andExpect(jsonPath("$.startTime").value(DEFAULT_START_TIME))
            .andExpect(jsonPath("$.endTime").value(DEFAULT_END_TIME))
            .andExpect(jsonPath("$.capacity").value(DEFAULT_CAPACITY))
            .andExpect(jsonPath("$.bookingMode").value(DEFAULT_BOOKING_MODE.toString()))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE));
    }

    @Test
    @Transactional
    void getNonExistingShiftTemplate() throws Exception {
        // Get the shiftTemplate
        restShiftTemplateMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingShiftTemplate() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        shiftTemplateSearchRepository.save(shiftTemplate);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());

        // Update the shiftTemplate
        ShiftTemplate updatedShiftTemplate = shiftTemplateRepository.findById(shiftTemplate.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedShiftTemplate are not directly saved in db
        em.detach(updatedShiftTemplate);
        updatedShiftTemplate
            .weekday(UPDATED_WEEKDAY)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .bookingMode(UPDATED_BOOKING_MODE)
            .active(UPDATED_ACTIVE);
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(updatedShiftTemplate);

        restShiftTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shiftTemplateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftTemplateDTO))
            )
            .andExpect(status().isOk());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedShiftTemplateToMatchAllProperties(updatedShiftTemplate);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ShiftTemplate> shiftTemplateSearchList = Streamable.of(shiftTemplateSearchRepository.findAll()).toList();
                ShiftTemplate testShiftTemplateSearch = shiftTemplateSearchList.get(searchDatabaseSizeAfter - 1);

                assertShiftTemplateAllPropertiesEquals(testShiftTemplateSearch, updatedShiftTemplate);
            });
    }

    @Test
    @Transactional
    void putNonExistingShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, shiftTemplateDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(shiftTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateShiftTemplateWithPatch() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shiftTemplate using partial update
        ShiftTemplate partialUpdatedShiftTemplate = new ShiftTemplate();
        partialUpdatedShiftTemplate.setId(shiftTemplate.getId());

        partialUpdatedShiftTemplate.endTime(UPDATED_END_TIME).capacity(UPDATED_CAPACITY);

        restShiftTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShiftTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedShiftTemplate))
            )
            .andExpect(status().isOk());

        // Validate the ShiftTemplate in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShiftTemplateUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedShiftTemplate, shiftTemplate),
            getPersistedShiftTemplate(shiftTemplate)
        );
    }

    @Test
    @Transactional
    void fullUpdateShiftTemplateWithPatch() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shiftTemplate using partial update
        ShiftTemplate partialUpdatedShiftTemplate = new ShiftTemplate();
        partialUpdatedShiftTemplate.setId(shiftTemplate.getId());

        partialUpdatedShiftTemplate
            .weekday(UPDATED_WEEKDAY)
            .startTime(UPDATED_START_TIME)
            .endTime(UPDATED_END_TIME)
            .capacity(UPDATED_CAPACITY)
            .bookingMode(UPDATED_BOOKING_MODE)
            .active(UPDATED_ACTIVE);

        restShiftTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedShiftTemplate.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedShiftTemplate))
            )
            .andExpect(status().isOk());

        // Validate the ShiftTemplate in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShiftTemplateUpdatableFieldsEquals(partialUpdatedShiftTemplate, getPersistedShiftTemplate(partialUpdatedShiftTemplate));
    }

    @Test
    @Transactional
    void patchNonExistingShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, shiftTemplateDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(shiftTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(shiftTemplateDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamShiftTemplate() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        shiftTemplate.setId(longCount.incrementAndGet());

        // Create the ShiftTemplate
        ShiftTemplateDTO shiftTemplateDTO = shiftTemplateMapper.toDto(shiftTemplate);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restShiftTemplateMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(shiftTemplateDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ShiftTemplate in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteShiftTemplate() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);
        shiftTemplateRepository.save(shiftTemplate);
        shiftTemplateSearchRepository.save(shiftTemplate);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the shiftTemplate
        restShiftTemplateMockMvc
            .perform(delete(ENTITY_API_URL_ID, shiftTemplate.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(shiftTemplateSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchShiftTemplate() throws Exception {
        // Initialize the database
        insertedShiftTemplate = shiftTemplateRepository.saveAndFlush(shiftTemplate);
        shiftTemplateSearchRepository.save(shiftTemplate);

        // Search the shiftTemplate
        restShiftTemplateMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + shiftTemplate.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(shiftTemplate.getId().intValue())))
            .andExpect(jsonPath("$.[*].weekday").value(hasItem(DEFAULT_WEEKDAY)))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME)))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME)))
            .andExpect(jsonPath("$.[*].capacity").value(hasItem(DEFAULT_CAPACITY)))
            .andExpect(jsonPath("$.[*].bookingMode").value(hasItem(DEFAULT_BOOKING_MODE.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    protected long getRepositoryCount() {
        return shiftTemplateRepository.count();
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

    protected ShiftTemplate getPersistedShiftTemplate(ShiftTemplate shiftTemplate) {
        return shiftTemplateRepository.findById(shiftTemplate.getId()).orElseThrow();
    }

    protected void assertPersistedShiftTemplateToMatchAllProperties(ShiftTemplate expectedShiftTemplate) {
        assertShiftTemplateAllPropertiesEquals(expectedShiftTemplate, getPersistedShiftTemplate(expectedShiftTemplate));
    }

    protected void assertPersistedShiftTemplateToMatchUpdatableProperties(ShiftTemplate expectedShiftTemplate) {
        assertShiftTemplateAllUpdatablePropertiesEquals(expectedShiftTemplate, getPersistedShiftTemplate(expectedShiftTemplate));
    }
}

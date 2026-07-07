package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ClinicAsserts.*;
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
import com.remotiex.clinicos.domain.enumeration.ConfirmationMode;
import com.remotiex.clinicos.domain.enumeration.FirstVisitFeeScope;
import com.remotiex.clinicos.domain.enumeration.QueuePolicy;
import com.remotiex.clinicos.repository.ClinicRepository;
import com.remotiex.clinicos.repository.search.ClinicSearchRepository;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.mapper.ClinicMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link ClinicResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ClinicResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_SLUG = "AAAAAAAAAA";
    private static final String UPDATED_SLUG = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIALTY = "AAAAAAAAAA";
    private static final String UPDATED_SPECIALTY = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_WHATSAPP_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_WHATSAPP_NUMBER = "BBBBBBBBBB";

    private static final ConfirmationMode DEFAULT_CONFIRMATION_MODE = ConfirmationMode.AUTO;
    private static final ConfirmationMode UPDATED_CONFIRMATION_MODE = ConfirmationMode.APPROVAL;

    private static final QueuePolicy DEFAULT_QUEUE_POLICY = QueuePolicy.STRICT_NUMBER;
    private static final QueuePolicy UPDATED_QUEUE_POLICY = QueuePolicy.ARRIVAL_ORDER;

    private static final FirstVisitFeeScope DEFAULT_FIRST_VISIT_FEE_SCOPE = FirstVisitFeeScope.NONE;
    private static final FirstVisitFeeScope UPDATED_FIRST_VISIT_FEE_SCOPE = FirstVisitFeeScope.CLINIC;

    private static final Integer DEFAULT_PENDING_TTL_MINUTES = 5;
    private static final Integer UPDATED_PENDING_TTL_MINUTES = 6;

    private static final Integer DEFAULT_NO_SHOW_AUTO_HOURS = 0;
    private static final Integer UPDATED_NO_SHOW_AUTO_HOURS = 1;

    private static final String ENTITY_API_URL = "/api/clinics";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/clinics/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClinicRepository clinicRepository;

    @Autowired
    private ClinicMapper clinicMapper;

    @Autowired
    private ClinicSearchRepository clinicSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restClinicMockMvc;

    private Clinic clinic;

    private Clinic insertedClinic;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Clinic createEntity() {
        return new Clinic()
            .name(DEFAULT_NAME)
            .slug(DEFAULT_SLUG)
            .specialty(DEFAULT_SPECIALTY)
            .address(DEFAULT_ADDRESS)
            .phone(DEFAULT_PHONE)
            .whatsappNumber(DEFAULT_WHATSAPP_NUMBER)
            .confirmationMode(DEFAULT_CONFIRMATION_MODE)
            .queuePolicy(DEFAULT_QUEUE_POLICY)
            .firstVisitFeeScope(DEFAULT_FIRST_VISIT_FEE_SCOPE)
            .pendingTtlMinutes(DEFAULT_PENDING_TTL_MINUTES)
            .noShowAutoHours(DEFAULT_NO_SHOW_AUTO_HOURS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Clinic createUpdatedEntity() {
        return new Clinic()
            .name(UPDATED_NAME)
            .slug(UPDATED_SLUG)
            .specialty(UPDATED_SPECIALTY)
            .address(UPDATED_ADDRESS)
            .phone(UPDATED_PHONE)
            .whatsappNumber(UPDATED_WHATSAPP_NUMBER)
            .confirmationMode(UPDATED_CONFIRMATION_MODE)
            .queuePolicy(UPDATED_QUEUE_POLICY)
            .firstVisitFeeScope(UPDATED_FIRST_VISIT_FEE_SCOPE)
            .pendingTtlMinutes(UPDATED_PENDING_TTL_MINUTES)
            .noShowAutoHours(UPDATED_NO_SHOW_AUTO_HOURS);
    }

    @BeforeEach
    void initTest() {
        clinic = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedClinic != null) {
            clinicRepository.delete(insertedClinic);
            clinicSearchRepository.delete(insertedClinic);
            insertedClinic = null;
        }
    }

    @Test
    @Transactional
    void createClinic() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);
        var returnedClinicDTO = om.readValue(
            restClinicMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ClinicDTO.class
        );

        // Validate the Clinic in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedClinic = clinicMapper.toEntity(returnedClinicDTO);
        assertClinicUpdatableFieldsEquals(returnedClinic, getPersistedClinic(returnedClinic));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedClinic = returnedClinic;
    }

    @Test
    @Transactional
    void createClinicWithExistingId() throws Exception {
        // Create the Clinic with an existing ID
        clinic.setId(1L);
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // set the field null
        clinic.setName(null);

        // Create the Clinic, which fails.
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkSlugIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // set the field null
        clinic.setSlug(null);

        // Create the Clinic, which fails.
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkConfirmationModeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // set the field null
        clinic.setConfirmationMode(null);

        // Create the Clinic, which fails.
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQueuePolicyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // set the field null
        clinic.setQueuePolicy(null);

        // Create the Clinic, which fails.
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFirstVisitFeeScopeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        // set the field null
        clinic.setFirstVisitFeeScope(null);

        // Create the Clinic, which fails.
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        restClinicMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllClinics() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);

        // Get all the clinicList
        restClinicMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinic.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].slug").value(hasItem(DEFAULT_SLUG)))
            .andExpect(jsonPath("$.[*].specialty").value(hasItem(DEFAULT_SPECIALTY)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].whatsappNumber").value(hasItem(DEFAULT_WHATSAPP_NUMBER)))
            .andExpect(jsonPath("$.[*].confirmationMode").value(hasItem(DEFAULT_CONFIRMATION_MODE.toString())))
            .andExpect(jsonPath("$.[*].queuePolicy").value(hasItem(DEFAULT_QUEUE_POLICY.toString())))
            .andExpect(jsonPath("$.[*].firstVisitFeeScope").value(hasItem(DEFAULT_FIRST_VISIT_FEE_SCOPE.toString())))
            .andExpect(jsonPath("$.[*].pendingTtlMinutes").value(hasItem(DEFAULT_PENDING_TTL_MINUTES)))
            .andExpect(jsonPath("$.[*].noShowAutoHours").value(hasItem(DEFAULT_NO_SHOW_AUTO_HOURS)));
    }

    @Test
    @Transactional
    void getClinic() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);

        // Get the clinic
        restClinicMockMvc
            .perform(get(ENTITY_API_URL_ID, clinic.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(clinic.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.slug").value(DEFAULT_SLUG))
            .andExpect(jsonPath("$.specialty").value(DEFAULT_SPECIALTY))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.whatsappNumber").value(DEFAULT_WHATSAPP_NUMBER))
            .andExpect(jsonPath("$.confirmationMode").value(DEFAULT_CONFIRMATION_MODE.toString()))
            .andExpect(jsonPath("$.queuePolicy").value(DEFAULT_QUEUE_POLICY.toString()))
            .andExpect(jsonPath("$.firstVisitFeeScope").value(DEFAULT_FIRST_VISIT_FEE_SCOPE.toString()))
            .andExpect(jsonPath("$.pendingTtlMinutes").value(DEFAULT_PENDING_TTL_MINUTES))
            .andExpect(jsonPath("$.noShowAutoHours").value(DEFAULT_NO_SHOW_AUTO_HOURS));
    }

    @Test
    @Transactional
    void getNonExistingClinic() throws Exception {
        // Get the clinic
        restClinicMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingClinic() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        clinicSearchRepository.save(clinic);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());

        // Update the clinic
        Clinic updatedClinic = clinicRepository.findById(clinic.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedClinic are not directly saved in db
        em.detach(updatedClinic);
        updatedClinic
            .name(UPDATED_NAME)
            .slug(UPDATED_SLUG)
            .specialty(UPDATED_SPECIALTY)
            .address(UPDATED_ADDRESS)
            .phone(UPDATED_PHONE)
            .whatsappNumber(UPDATED_WHATSAPP_NUMBER)
            .confirmationMode(UPDATED_CONFIRMATION_MODE)
            .queuePolicy(UPDATED_QUEUE_POLICY)
            .firstVisitFeeScope(UPDATED_FIRST_VISIT_FEE_SCOPE)
            .pendingTtlMinutes(UPDATED_PENDING_TTL_MINUTES)
            .noShowAutoHours(UPDATED_NO_SHOW_AUTO_HOURS);
        ClinicDTO clinicDTO = clinicMapper.toDto(updatedClinic);

        restClinicMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO))
            )
            .andExpect(status().isOk());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedClinicToMatchAllProperties(updatedClinic);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Clinic> clinicSearchList = Streamable.of(clinicSearchRepository.findAll()).toList();
                Clinic testClinicSearch = clinicSearchList.get(searchDatabaseSizeAfter - 1);

                assertClinicAllPropertiesEquals(testClinicSearch, updatedClinic);
            });
    }

    @Test
    @Transactional
    void putNonExistingClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateClinicWithPatch() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinic using partial update
        Clinic partialUpdatedClinic = new Clinic();
        partialUpdatedClinic.setId(clinic.getId());

        partialUpdatedClinic
            .name(UPDATED_NAME)
            .slug(UPDATED_SLUG)
            .address(UPDATED_ADDRESS)
            .phone(UPDATED_PHONE)
            .whatsappNumber(UPDATED_WHATSAPP_NUMBER)
            .firstVisitFeeScope(UPDATED_FIRST_VISIT_FEE_SCOPE)
            .noShowAutoHours(UPDATED_NO_SHOW_AUTO_HOURS);

        restClinicMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinic.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinic))
            )
            .andExpect(status().isOk());

        // Validate the Clinic in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedClinic, clinic), getPersistedClinic(clinic));
    }

    @Test
    @Transactional
    void fullUpdateClinicWithPatch() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinic using partial update
        Clinic partialUpdatedClinic = new Clinic();
        partialUpdatedClinic.setId(clinic.getId());

        partialUpdatedClinic
            .name(UPDATED_NAME)
            .slug(UPDATED_SLUG)
            .specialty(UPDATED_SPECIALTY)
            .address(UPDATED_ADDRESS)
            .phone(UPDATED_PHONE)
            .whatsappNumber(UPDATED_WHATSAPP_NUMBER)
            .confirmationMode(UPDATED_CONFIRMATION_MODE)
            .queuePolicy(UPDATED_QUEUE_POLICY)
            .firstVisitFeeScope(UPDATED_FIRST_VISIT_FEE_SCOPE)
            .pendingTtlMinutes(UPDATED_PENDING_TTL_MINUTES)
            .noShowAutoHours(UPDATED_NO_SHOW_AUTO_HOURS);

        restClinicMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinic.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinic))
            )
            .andExpect(status().isOk());

        // Validate the Clinic in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicUpdatableFieldsEquals(partialUpdatedClinic, getPersistedClinic(partialUpdatedClinic));
    }

    @Test
    @Transactional
    void patchNonExistingClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, clinicDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamClinic() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        clinic.setId(longCount.incrementAndGet());

        // Create the Clinic
        ClinicDTO clinicDTO = clinicMapper.toDto(clinic);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(clinicDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Clinic in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteClinic() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);
        clinicRepository.save(clinic);
        clinicSearchRepository.save(clinic);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the clinic
        restClinicMockMvc
            .perform(delete(ENTITY_API_URL_ID, clinic.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchClinic() throws Exception {
        // Initialize the database
        insertedClinic = clinicRepository.saveAndFlush(clinic);
        clinicSearchRepository.save(clinic);

        // Search the clinic
        restClinicMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + clinic.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinic.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].slug").value(hasItem(DEFAULT_SLUG)))
            .andExpect(jsonPath("$.[*].specialty").value(hasItem(DEFAULT_SPECIALTY)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].whatsappNumber").value(hasItem(DEFAULT_WHATSAPP_NUMBER)))
            .andExpect(jsonPath("$.[*].confirmationMode").value(hasItem(DEFAULT_CONFIRMATION_MODE.toString())))
            .andExpect(jsonPath("$.[*].queuePolicy").value(hasItem(DEFAULT_QUEUE_POLICY.toString())))
            .andExpect(jsonPath("$.[*].firstVisitFeeScope").value(hasItem(DEFAULT_FIRST_VISIT_FEE_SCOPE.toString())))
            .andExpect(jsonPath("$.[*].pendingTtlMinutes").value(hasItem(DEFAULT_PENDING_TTL_MINUTES)))
            .andExpect(jsonPath("$.[*].noShowAutoHours").value(hasItem(DEFAULT_NO_SHOW_AUTO_HOURS)));
    }

    protected long getRepositoryCount() {
        return clinicRepository.count();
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

    protected Clinic getPersistedClinic(Clinic clinic) {
        return clinicRepository.findById(clinic.getId()).orElseThrow();
    }

    protected void assertPersistedClinicToMatchAllProperties(Clinic expectedClinic) {
        assertClinicAllPropertiesEquals(expectedClinic, getPersistedClinic(expectedClinic));
    }

    protected void assertPersistedClinicToMatchUpdatableProperties(Clinic expectedClinic) {
        assertClinicAllUpdatablePropertiesEquals(expectedClinic, getPersistedClinic(expectedClinic));
    }
}

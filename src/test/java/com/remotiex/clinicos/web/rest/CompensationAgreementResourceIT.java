package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.CompensationAgreementAsserts.*;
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
import com.remotiex.clinicos.domain.CompensationAgreement;
import com.remotiex.clinicos.domain.enumeration.CollectionBy;
import com.remotiex.clinicos.domain.enumeration.CompModel;
import com.remotiex.clinicos.repository.CompensationAgreementRepository;
import com.remotiex.clinicos.repository.search.CompensationAgreementSearchRepository;
import com.remotiex.clinicos.service.CompensationAgreementService;
import com.remotiex.clinicos.service.dto.CompensationAgreementDTO;
import com.remotiex.clinicos.service.mapper.CompensationAgreementMapper;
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
 * Integration tests for the {@link CompensationAgreementResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CompensationAgreementResourceIT {

    private static final CompModel DEFAULT_MODEL = CompModel.PERCENTAGE;
    private static final CompModel UPDATED_MODEL = CompModel.SHIFT_RENT;

    private static final String DEFAULT_PARAMS_JSON = "AAAAAAAAAA";
    private static final String UPDATED_PARAMS_JSON = "BBBBBBBBBB";

    private static final CollectionBy DEFAULT_COLLECTION_BY = CollectionBy.CLINIC;
    private static final CollectionBy UPDATED_COLLECTION_BY = CollectionBy.DOCTOR;

    private static final LocalDate DEFAULT_EFFECTIVE_FROM = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EFFECTIVE_FROM = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_EFFECTIVE_TO = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EFFECTIVE_TO = LocalDate.now(ZoneId.systemDefault());

    private static final String ENTITY_API_URL = "/api/compensation-agreements";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/compensation-agreements/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CompensationAgreementRepository compensationAgreementRepository;

    @Mock
    private CompensationAgreementRepository compensationAgreementRepositoryMock;

    @Autowired
    private CompensationAgreementMapper compensationAgreementMapper;

    @Mock
    private CompensationAgreementService compensationAgreementServiceMock;

    @Autowired
    private CompensationAgreementSearchRepository compensationAgreementSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCompensationAgreementMockMvc;

    private CompensationAgreement compensationAgreement;

    private CompensationAgreement insertedCompensationAgreement;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CompensationAgreement createEntity(EntityManager em) {
        CompensationAgreement compensationAgreement = new CompensationAgreement()
            .model(DEFAULT_MODEL)
            .paramsJson(DEFAULT_PARAMS_JSON)
            .collectionBy(DEFAULT_COLLECTION_BY)
            .effectiveFrom(DEFAULT_EFFECTIVE_FROM)
            .effectiveTo(DEFAULT_EFFECTIVE_TO);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        compensationAgreement.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        compensationAgreement.setDoctorMember(clinicMember);
        return compensationAgreement;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CompensationAgreement createUpdatedEntity(EntityManager em) {
        CompensationAgreement updatedCompensationAgreement = new CompensationAgreement()
            .model(UPDATED_MODEL)
            .paramsJson(UPDATED_PARAMS_JSON)
            .collectionBy(UPDATED_COLLECTION_BY)
            .effectiveFrom(UPDATED_EFFECTIVE_FROM)
            .effectiveTo(UPDATED_EFFECTIVE_TO);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedCompensationAgreement.setClinic(clinic);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createUpdatedEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        updatedCompensationAgreement.setDoctorMember(clinicMember);
        return updatedCompensationAgreement;
    }

    @BeforeEach
    void initTest() {
        compensationAgreement = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCompensationAgreement != null) {
            compensationAgreementRepository.delete(insertedCompensationAgreement);
            compensationAgreementSearchRepository.delete(insertedCompensationAgreement);
            insertedCompensationAgreement = null;
        }
    }

    @Test
    @Transactional
    void createCompensationAgreement() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);
        var returnedCompensationAgreementDTO = om.readValue(
            restCompensationAgreementMockMvc
                .perform(
                    post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(compensationAgreementDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CompensationAgreementDTO.class
        );

        // Validate the CompensationAgreement in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCompensationAgreement = compensationAgreementMapper.toEntity(returnedCompensationAgreementDTO);
        assertCompensationAgreementUpdatableFieldsEquals(
            returnedCompensationAgreement,
            getPersistedCompensationAgreement(returnedCompensationAgreement)
        );

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedCompensationAgreement = returnedCompensationAgreement;
    }

    @Test
    @Transactional
    void createCompensationAgreementWithExistingId() throws Exception {
        // Create the CompensationAgreement with an existing ID
        compensationAgreement.setId(1L);
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCompensationAgreementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(compensationAgreementDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkModelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        // set the field null
        compensationAgreement.setModel(null);

        // Create the CompensationAgreement, which fails.
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        restCompensationAgreementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(compensationAgreementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEffectiveFromIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        // set the field null
        compensationAgreement.setEffectiveFrom(null);

        // Create the CompensationAgreement, which fails.
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        restCompensationAgreementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(compensationAgreementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCompensationAgreements() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);

        // Get all the compensationAgreementList
        restCompensationAgreementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(compensationAgreement.getId().intValue())))
            .andExpect(jsonPath("$.[*].model").value(hasItem(DEFAULT_MODEL.toString())))
            .andExpect(jsonPath("$.[*].paramsJson").value(hasItem(DEFAULT_PARAMS_JSON)))
            .andExpect(jsonPath("$.[*].collectionBy").value(hasItem(DEFAULT_COLLECTION_BY.toString())))
            .andExpect(jsonPath("$.[*].effectiveFrom").value(hasItem(DEFAULT_EFFECTIVE_FROM.toString())))
            .andExpect(jsonPath("$.[*].effectiveTo").value(hasItem(DEFAULT_EFFECTIVE_TO.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCompensationAgreementsWithEagerRelationshipsIsEnabled() throws Exception {
        when(compensationAgreementServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCompensationAgreementMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(compensationAgreementServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCompensationAgreementsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(compensationAgreementServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCompensationAgreementMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(compensationAgreementRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCompensationAgreement() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);

        // Get the compensationAgreement
        restCompensationAgreementMockMvc
            .perform(get(ENTITY_API_URL_ID, compensationAgreement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(compensationAgreement.getId().intValue()))
            .andExpect(jsonPath("$.model").value(DEFAULT_MODEL.toString()))
            .andExpect(jsonPath("$.paramsJson").value(DEFAULT_PARAMS_JSON))
            .andExpect(jsonPath("$.collectionBy").value(DEFAULT_COLLECTION_BY.toString()))
            .andExpect(jsonPath("$.effectiveFrom").value(DEFAULT_EFFECTIVE_FROM.toString()))
            .andExpect(jsonPath("$.effectiveTo").value(DEFAULT_EFFECTIVE_TO.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCompensationAgreement() throws Exception {
        // Get the compensationAgreement
        restCompensationAgreementMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCompensationAgreement() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        compensationAgreementSearchRepository.save(compensationAgreement);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());

        // Update the compensationAgreement
        CompensationAgreement updatedCompensationAgreement = compensationAgreementRepository
            .findById(compensationAgreement.getId())
            .orElseThrow();
        // Disconnect from session so that the updates on updatedCompensationAgreement are not directly saved in db
        em.detach(updatedCompensationAgreement);
        updatedCompensationAgreement
            .model(UPDATED_MODEL)
            .paramsJson(UPDATED_PARAMS_JSON)
            .collectionBy(UPDATED_COLLECTION_BY)
            .effectiveFrom(UPDATED_EFFECTIVE_FROM)
            .effectiveTo(UPDATED_EFFECTIVE_TO);
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(updatedCompensationAgreement);

        restCompensationAgreementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, compensationAgreementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isOk());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCompensationAgreementToMatchAllProperties(updatedCompensationAgreement);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<CompensationAgreement> compensationAgreementSearchList = Streamable.of(
                    compensationAgreementSearchRepository.findAll()
                ).toList();
                CompensationAgreement testCompensationAgreementSearch = compensationAgreementSearchList.get(searchDatabaseSizeAfter - 1);

                assertCompensationAgreementAllPropertiesEquals(testCompensationAgreementSearch, updatedCompensationAgreement);
            });
    }

    @Test
    @Transactional
    void putNonExistingCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, compensationAgreementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(compensationAgreementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCompensationAgreementWithPatch() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the compensationAgreement using partial update
        CompensationAgreement partialUpdatedCompensationAgreement = new CompensationAgreement();
        partialUpdatedCompensationAgreement.setId(compensationAgreement.getId());

        partialUpdatedCompensationAgreement.effectiveTo(UPDATED_EFFECTIVE_TO);

        restCompensationAgreementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCompensationAgreement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCompensationAgreement))
            )
            .andExpect(status().isOk());

        // Validate the CompensationAgreement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCompensationAgreementUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCompensationAgreement, compensationAgreement),
            getPersistedCompensationAgreement(compensationAgreement)
        );
    }

    @Test
    @Transactional
    void fullUpdateCompensationAgreementWithPatch() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the compensationAgreement using partial update
        CompensationAgreement partialUpdatedCompensationAgreement = new CompensationAgreement();
        partialUpdatedCompensationAgreement.setId(compensationAgreement.getId());

        partialUpdatedCompensationAgreement
            .model(UPDATED_MODEL)
            .paramsJson(UPDATED_PARAMS_JSON)
            .collectionBy(UPDATED_COLLECTION_BY)
            .effectiveFrom(UPDATED_EFFECTIVE_FROM)
            .effectiveTo(UPDATED_EFFECTIVE_TO);

        restCompensationAgreementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCompensationAgreement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCompensationAgreement))
            )
            .andExpect(status().isOk());

        // Validate the CompensationAgreement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCompensationAgreementUpdatableFieldsEquals(
            partialUpdatedCompensationAgreement,
            getPersistedCompensationAgreement(partialUpdatedCompensationAgreement)
        );
    }

    @Test
    @Transactional
    void patchNonExistingCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, compensationAgreementDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCompensationAgreement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        compensationAgreement.setId(longCount.incrementAndGet());

        // Create the CompensationAgreement
        CompensationAgreementDTO compensationAgreementDTO = compensationAgreementMapper.toDto(compensationAgreement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCompensationAgreementMockMvc
            .perform(
                patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(compensationAgreementDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the CompensationAgreement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCompensationAgreement() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);
        compensationAgreementRepository.save(compensationAgreement);
        compensationAgreementSearchRepository.save(compensationAgreement);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the compensationAgreement
        restCompensationAgreementMockMvc
            .perform(delete(ENTITY_API_URL_ID, compensationAgreement.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(compensationAgreementSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCompensationAgreement() throws Exception {
        // Initialize the database
        insertedCompensationAgreement = compensationAgreementRepository.saveAndFlush(compensationAgreement);
        compensationAgreementSearchRepository.save(compensationAgreement);

        // Search the compensationAgreement
        restCompensationAgreementMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + compensationAgreement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(compensationAgreement.getId().intValue())))
            .andExpect(jsonPath("$.[*].model").value(hasItem(DEFAULT_MODEL.toString())))
            .andExpect(jsonPath("$.[*].paramsJson").value(hasItem(DEFAULT_PARAMS_JSON.toString())))
            .andExpect(jsonPath("$.[*].collectionBy").value(hasItem(DEFAULT_COLLECTION_BY.toString())))
            .andExpect(jsonPath("$.[*].effectiveFrom").value(hasItem(DEFAULT_EFFECTIVE_FROM.toString())))
            .andExpect(jsonPath("$.[*].effectiveTo").value(hasItem(DEFAULT_EFFECTIVE_TO.toString())));
    }

    protected long getRepositoryCount() {
        return compensationAgreementRepository.count();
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

    protected CompensationAgreement getPersistedCompensationAgreement(CompensationAgreement compensationAgreement) {
        return compensationAgreementRepository.findById(compensationAgreement.getId()).orElseThrow();
    }

    protected void assertPersistedCompensationAgreementToMatchAllProperties(CompensationAgreement expectedCompensationAgreement) {
        assertCompensationAgreementAllPropertiesEquals(
            expectedCompensationAgreement,
            getPersistedCompensationAgreement(expectedCompensationAgreement)
        );
    }

    protected void assertPersistedCompensationAgreementToMatchUpdatableProperties(CompensationAgreement expectedCompensationAgreement) {
        assertCompensationAgreementAllUpdatablePropertiesEquals(
            expectedCompensationAgreement,
            getPersistedCompensationAgreement(expectedCompensationAgreement)
        );
    }
}

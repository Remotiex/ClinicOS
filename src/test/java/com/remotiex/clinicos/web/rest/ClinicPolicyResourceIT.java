package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ClinicPolicyAsserts.*;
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
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.repository.ClinicPolicyRepository;
import com.remotiex.clinicos.repository.search.ClinicPolicySearchRepository;
import com.remotiex.clinicos.service.ClinicPolicyService;
import com.remotiex.clinicos.service.dto.ClinicPolicyDTO;
import com.remotiex.clinicos.service.mapper.ClinicPolicyMapper;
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
 * Integration tests for the {@link ClinicPolicyResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ClinicPolicyResourceIT {

    private static final Integer DEFAULT_VERSION = 1;
    private static final Integer UPDATED_VERSION = 2;

    private static final String DEFAULT_CONTENT_JSON = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT_JSON = "BBBBBBBBBB";

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/clinic-policies";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/clinic-policies/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClinicPolicyRepository clinicPolicyRepository;

    @Mock
    private ClinicPolicyRepository clinicPolicyRepositoryMock;

    @Autowired
    private ClinicPolicyMapper clinicPolicyMapper;

    @Mock
    private ClinicPolicyService clinicPolicyServiceMock;

    @Autowired
    private ClinicPolicySearchRepository clinicPolicySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restClinicPolicyMockMvc;

    private ClinicPolicy clinicPolicy;

    private ClinicPolicy insertedClinicPolicy;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicPolicy createEntity(EntityManager em) {
        ClinicPolicy clinicPolicy = new ClinicPolicy().version(DEFAULT_VERSION).contentJson(DEFAULT_CONTENT_JSON).active(DEFAULT_ACTIVE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        clinicPolicy.setClinic(clinic);
        return clinicPolicy;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicPolicy createUpdatedEntity(EntityManager em) {
        ClinicPolicy updatedClinicPolicy = new ClinicPolicy()
            .version(UPDATED_VERSION)
            .contentJson(UPDATED_CONTENT_JSON)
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
        updatedClinicPolicy.setClinic(clinic);
        return updatedClinicPolicy;
    }

    @BeforeEach
    void initTest() {
        clinicPolicy = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedClinicPolicy != null) {
            clinicPolicyRepository.delete(insertedClinicPolicy);
            clinicPolicySearchRepository.delete(insertedClinicPolicy);
            insertedClinicPolicy = null;
        }
    }

    @Test
    @Transactional
    void createClinicPolicy() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);
        var returnedClinicPolicyDTO = om.readValue(
            restClinicPolicyMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicPolicyDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ClinicPolicyDTO.class
        );

        // Validate the ClinicPolicy in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedClinicPolicy = clinicPolicyMapper.toEntity(returnedClinicPolicyDTO);
        assertClinicPolicyUpdatableFieldsEquals(returnedClinicPolicy, getPersistedClinicPolicy(returnedClinicPolicy));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedClinicPolicy = returnedClinicPolicy;
    }

    @Test
    @Transactional
    void createClinicPolicyWithExistingId() throws Exception {
        // Create the ClinicPolicy with an existing ID
        clinicPolicy.setId(1L);
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restClinicPolicyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicPolicyDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkVersionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        // set the field null
        clinicPolicy.setVersion(null);

        // Create the ClinicPolicy, which fails.
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        restClinicPolicyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicPolicyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        // set the field null
        clinicPolicy.setActive(null);

        // Create the ClinicPolicy, which fails.
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        restClinicPolicyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicPolicyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllClinicPolicies() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);

        // Get all the clinicPolicyList
        restClinicPolicyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicPolicy.getId().intValue())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].contentJson").value(hasItem(DEFAULT_CONTENT_JSON)))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllClinicPoliciesWithEagerRelationshipsIsEnabled() throws Exception {
        when(clinicPolicyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restClinicPolicyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(clinicPolicyServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllClinicPoliciesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(clinicPolicyServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restClinicPolicyMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(clinicPolicyRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getClinicPolicy() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);

        // Get the clinicPolicy
        restClinicPolicyMockMvc
            .perform(get(ENTITY_API_URL_ID, clinicPolicy.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(clinicPolicy.getId().intValue()))
            .andExpect(jsonPath("$.version").value(DEFAULT_VERSION))
            .andExpect(jsonPath("$.contentJson").value(DEFAULT_CONTENT_JSON))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE));
    }

    @Test
    @Transactional
    void getNonExistingClinicPolicy() throws Exception {
        // Get the clinicPolicy
        restClinicPolicyMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingClinicPolicy() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        clinicPolicySearchRepository.save(clinicPolicy);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());

        // Update the clinicPolicy
        ClinicPolicy updatedClinicPolicy = clinicPolicyRepository.findById(clinicPolicy.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedClinicPolicy are not directly saved in db
        em.detach(updatedClinicPolicy);
        updatedClinicPolicy.version(UPDATED_VERSION).contentJson(UPDATED_CONTENT_JSON).active(UPDATED_ACTIVE);
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(updatedClinicPolicy);

        restClinicPolicyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicPolicyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicPolicyDTO))
            )
            .andExpect(status().isOk());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedClinicPolicyToMatchAllProperties(updatedClinicPolicy);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ClinicPolicy> clinicPolicySearchList = Streamable.of(clinicPolicySearchRepository.findAll()).toList();
                ClinicPolicy testClinicPolicySearch = clinicPolicySearchList.get(searchDatabaseSizeAfter - 1);

                assertClinicPolicyAllPropertiesEquals(testClinicPolicySearch, updatedClinicPolicy);
            });
    }

    @Test
    @Transactional
    void putNonExistingClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicPolicyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicPolicyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicPolicyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicPolicyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateClinicPolicyWithPatch() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicPolicy using partial update
        ClinicPolicy partialUpdatedClinicPolicy = new ClinicPolicy();
        partialUpdatedClinicPolicy.setId(clinicPolicy.getId());

        partialUpdatedClinicPolicy.active(UPDATED_ACTIVE);

        restClinicPolicyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicPolicy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicPolicy))
            )
            .andExpect(status().isOk());

        // Validate the ClinicPolicy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicPolicyUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedClinicPolicy, clinicPolicy),
            getPersistedClinicPolicy(clinicPolicy)
        );
    }

    @Test
    @Transactional
    void fullUpdateClinicPolicyWithPatch() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicPolicy using partial update
        ClinicPolicy partialUpdatedClinicPolicy = new ClinicPolicy();
        partialUpdatedClinicPolicy.setId(clinicPolicy.getId());

        partialUpdatedClinicPolicy.version(UPDATED_VERSION).contentJson(UPDATED_CONTENT_JSON).active(UPDATED_ACTIVE);

        restClinicPolicyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicPolicy.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicPolicy))
            )
            .andExpect(status().isOk());

        // Validate the ClinicPolicy in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicPolicyUpdatableFieldsEquals(partialUpdatedClinicPolicy, getPersistedClinicPolicy(partialUpdatedClinicPolicy));
    }

    @Test
    @Transactional
    void patchNonExistingClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, clinicPolicyDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicPolicyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicPolicyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamClinicPolicy() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        clinicPolicy.setId(longCount.incrementAndGet());

        // Create the ClinicPolicy
        ClinicPolicyDTO clinicPolicyDTO = clinicPolicyMapper.toDto(clinicPolicy);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicPolicyMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(clinicPolicyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicPolicy in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteClinicPolicy() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);
        clinicPolicyRepository.save(clinicPolicy);
        clinicPolicySearchRepository.save(clinicPolicy);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the clinicPolicy
        restClinicPolicyMockMvc
            .perform(delete(ENTITY_API_URL_ID, clinicPolicy.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicPolicySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchClinicPolicy() throws Exception {
        // Initialize the database
        insertedClinicPolicy = clinicPolicyRepository.saveAndFlush(clinicPolicy);
        clinicPolicySearchRepository.save(clinicPolicy);

        // Search the clinicPolicy
        restClinicPolicyMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + clinicPolicy.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicPolicy.getId().intValue())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].contentJson").value(hasItem(DEFAULT_CONTENT_JSON.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    protected long getRepositoryCount() {
        return clinicPolicyRepository.count();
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

    protected ClinicPolicy getPersistedClinicPolicy(ClinicPolicy clinicPolicy) {
        return clinicPolicyRepository.findById(clinicPolicy.getId()).orElseThrow();
    }

    protected void assertPersistedClinicPolicyToMatchAllProperties(ClinicPolicy expectedClinicPolicy) {
        assertClinicPolicyAllPropertiesEquals(expectedClinicPolicy, getPersistedClinicPolicy(expectedClinicPolicy));
    }

    protected void assertPersistedClinicPolicyToMatchUpdatableProperties(ClinicPolicy expectedClinicPolicy) {
        assertClinicPolicyAllUpdatablePropertiesEquals(expectedClinicPolicy, getPersistedClinicPolicy(expectedClinicPolicy));
    }
}

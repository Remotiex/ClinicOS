package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ExternalLocationAsserts.*;
import static com.remotiex.clinicos.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.remotiex.clinicos.IntegrationTest;
import com.remotiex.clinicos.domain.ExternalLocation;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.repository.ExternalLocationRepository;
import com.remotiex.clinicos.repository.search.ExternalLocationSearchRepository;
import com.remotiex.clinicos.service.ExternalLocationService;
import com.remotiex.clinicos.service.dto.ExternalLocationDTO;
import com.remotiex.clinicos.service.mapper.ExternalLocationMapper;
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
 * Integration tests for the {@link ExternalLocationResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ExternalLocationResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_AREA = "AAAAAAAAAA";
    private static final String UPDATED_AREA = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/external-locations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/external-locations/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ExternalLocationRepository externalLocationRepository;

    @Mock
    private ExternalLocationRepository externalLocationRepositoryMock;

    @Autowired
    private ExternalLocationMapper externalLocationMapper;

    @Mock
    private ExternalLocationService externalLocationServiceMock;

    @Autowired
    private ExternalLocationSearchRepository externalLocationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restExternalLocationMockMvc;

    private ExternalLocation externalLocation;

    private ExternalLocation insertedExternalLocation;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ExternalLocation createEntity(EntityManager em) {
        ExternalLocation externalLocation = new ExternalLocation().name(DEFAULT_NAME).area(DEFAULT_AREA);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        externalLocation.setOwnerProfile(userProfile);
        return externalLocation;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ExternalLocation createUpdatedEntity(EntityManager em) {
        ExternalLocation updatedExternalLocation = new ExternalLocation().name(UPDATED_NAME).area(UPDATED_AREA);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createUpdatedEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        updatedExternalLocation.setOwnerProfile(userProfile);
        return updatedExternalLocation;
    }

    @BeforeEach
    void initTest() {
        externalLocation = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedExternalLocation != null) {
            externalLocationRepository.delete(insertedExternalLocation);
            externalLocationSearchRepository.delete(insertedExternalLocation);
            insertedExternalLocation = null;
        }
    }

    @Test
    @Transactional
    void createExternalLocation() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);
        var returnedExternalLocationDTO = om.readValue(
            restExternalLocationMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(externalLocationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ExternalLocationDTO.class
        );

        // Validate the ExternalLocation in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedExternalLocation = externalLocationMapper.toEntity(returnedExternalLocationDTO);
        assertExternalLocationUpdatableFieldsEquals(returnedExternalLocation, getPersistedExternalLocation(returnedExternalLocation));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedExternalLocation = returnedExternalLocation;
    }

    @Test
    @Transactional
    void createExternalLocationWithExistingId() throws Exception {
        // Create the ExternalLocation with an existing ID
        externalLocation.setId(1L);
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restExternalLocationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(externalLocationDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        // set the field null
        externalLocation.setName(null);

        // Create the ExternalLocation, which fails.
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        restExternalLocationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(externalLocationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllExternalLocations() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);

        // Get all the externalLocationList
        restExternalLocationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(externalLocation.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].area").value(hasItem(DEFAULT_AREA)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllExternalLocationsWithEagerRelationshipsIsEnabled() throws Exception {
        when(externalLocationServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restExternalLocationMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(externalLocationServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllExternalLocationsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(externalLocationServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restExternalLocationMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(externalLocationRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getExternalLocation() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);

        // Get the externalLocation
        restExternalLocationMockMvc
            .perform(get(ENTITY_API_URL_ID, externalLocation.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(externalLocation.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.area").value(DEFAULT_AREA));
    }

    @Test
    @Transactional
    void getNonExistingExternalLocation() throws Exception {
        // Get the externalLocation
        restExternalLocationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingExternalLocation() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        externalLocationSearchRepository.save(externalLocation);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());

        // Update the externalLocation
        ExternalLocation updatedExternalLocation = externalLocationRepository.findById(externalLocation.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedExternalLocation are not directly saved in db
        em.detach(updatedExternalLocation);
        updatedExternalLocation.name(UPDATED_NAME).area(UPDATED_AREA);
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(updatedExternalLocation);

        restExternalLocationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, externalLocationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(externalLocationDTO))
            )
            .andExpect(status().isOk());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedExternalLocationToMatchAllProperties(updatedExternalLocation);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ExternalLocation> externalLocationSearchList = Streamable.of(externalLocationSearchRepository.findAll()).toList();
                ExternalLocation testExternalLocationSearch = externalLocationSearchList.get(searchDatabaseSizeAfter - 1);

                assertExternalLocationAllPropertiesEquals(testExternalLocationSearch, updatedExternalLocation);
            });
    }

    @Test
    @Transactional
    void putNonExistingExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, externalLocationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(externalLocationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(externalLocationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(externalLocationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateExternalLocationWithPatch() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the externalLocation using partial update
        ExternalLocation partialUpdatedExternalLocation = new ExternalLocation();
        partialUpdatedExternalLocation.setId(externalLocation.getId());

        restExternalLocationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExternalLocation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExternalLocation))
            )
            .andExpect(status().isOk());

        // Validate the ExternalLocation in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExternalLocationUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedExternalLocation, externalLocation),
            getPersistedExternalLocation(externalLocation)
        );
    }

    @Test
    @Transactional
    void fullUpdateExternalLocationWithPatch() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the externalLocation using partial update
        ExternalLocation partialUpdatedExternalLocation = new ExternalLocation();
        partialUpdatedExternalLocation.setId(externalLocation.getId());

        partialUpdatedExternalLocation.name(UPDATED_NAME).area(UPDATED_AREA);

        restExternalLocationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExternalLocation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExternalLocation))
            )
            .andExpect(status().isOk());

        // Validate the ExternalLocation in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExternalLocationUpdatableFieldsEquals(
            partialUpdatedExternalLocation,
            getPersistedExternalLocation(partialUpdatedExternalLocation)
        );
    }

    @Test
    @Transactional
    void patchNonExistingExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, externalLocationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(externalLocationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(externalLocationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamExternalLocation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        externalLocation.setId(longCount.incrementAndGet());

        // Create the ExternalLocation
        ExternalLocationDTO externalLocationDTO = externalLocationMapper.toDto(externalLocation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExternalLocationMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(externalLocationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ExternalLocation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteExternalLocation() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);
        externalLocationRepository.save(externalLocation);
        externalLocationSearchRepository.save(externalLocation);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the externalLocation
        restExternalLocationMockMvc
            .perform(delete(ENTITY_API_URL_ID, externalLocation.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(externalLocationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchExternalLocation() throws Exception {
        // Initialize the database
        insertedExternalLocation = externalLocationRepository.saveAndFlush(externalLocation);
        externalLocationSearchRepository.save(externalLocation);

        // Search the externalLocation
        restExternalLocationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + externalLocation.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(externalLocation.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].area").value(hasItem(DEFAULT_AREA)));
    }

    protected long getRepositoryCount() {
        return externalLocationRepository.count();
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

    protected ExternalLocation getPersistedExternalLocation(ExternalLocation externalLocation) {
        return externalLocationRepository.findById(externalLocation.getId()).orElseThrow();
    }

    protected void assertPersistedExternalLocationToMatchAllProperties(ExternalLocation expectedExternalLocation) {
        assertExternalLocationAllPropertiesEquals(expectedExternalLocation, getPersistedExternalLocation(expectedExternalLocation));
    }

    protected void assertPersistedExternalLocationToMatchUpdatableProperties(ExternalLocation expectedExternalLocation) {
        assertExternalLocationAllUpdatablePropertiesEquals(
            expectedExternalLocation,
            getPersistedExternalLocation(expectedExternalLocation)
        );
    }
}

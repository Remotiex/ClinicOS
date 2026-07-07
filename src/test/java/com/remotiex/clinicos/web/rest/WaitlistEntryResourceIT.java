package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.WaitlistEntryAsserts.*;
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
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.WaitlistEntry;
import com.remotiex.clinicos.domain.enumeration.WaitlistStatus;
import com.remotiex.clinicos.repository.WaitlistEntryRepository;
import com.remotiex.clinicos.repository.search.WaitlistEntrySearchRepository;
import com.remotiex.clinicos.service.dto.WaitlistEntryDTO;
import com.remotiex.clinicos.service.mapper.WaitlistEntryMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link WaitlistEntryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WaitlistEntryResourceIT {

    private static final Integer DEFAULT_POSITION = 1;
    private static final Integer UPDATED_POSITION = 2;

    private static final WaitlistStatus DEFAULT_STATUS = WaitlistStatus.WAITING;
    private static final WaitlistStatus UPDATED_STATUS = WaitlistStatus.OFFERED;

    private static final Instant DEFAULT_OFFER_EXPIRES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_OFFER_EXPIRES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/waitlist-entries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/waitlist-entries/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WaitlistEntryRepository waitlistEntryRepository;

    @Autowired
    private WaitlistEntryMapper waitlistEntryMapper;

    @Autowired
    private WaitlistEntrySearchRepository waitlistEntrySearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWaitlistEntryMockMvc;

    private WaitlistEntry waitlistEntry;

    private WaitlistEntry insertedWaitlistEntry;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WaitlistEntry createEntity(EntityManager em) {
        WaitlistEntry waitlistEntry = new WaitlistEntry()
            .position(DEFAULT_POSITION)
            .status(DEFAULT_STATUS)
            .offerExpiresAt(DEFAULT_OFFER_EXPIRES_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        waitlistEntry.setClinic(clinic);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        waitlistEntry.setShiftInstance(shiftInstance);
        // Add required entity
        PatientProfile patientProfile;
        if (TestUtil.findAll(em, PatientProfile.class).isEmpty()) {
            patientProfile = PatientProfileResourceIT.createEntity(em);
            em.persist(patientProfile);
            em.flush();
        } else {
            patientProfile = TestUtil.findAll(em, PatientProfile.class).get(0);
        }
        waitlistEntry.setProfile(patientProfile);
        return waitlistEntry;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WaitlistEntry createUpdatedEntity(EntityManager em) {
        WaitlistEntry updatedWaitlistEntry = new WaitlistEntry()
            .position(UPDATED_POSITION)
            .status(UPDATED_STATUS)
            .offerExpiresAt(UPDATED_OFFER_EXPIRES_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedWaitlistEntry.setClinic(clinic);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createUpdatedEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        updatedWaitlistEntry.setShiftInstance(shiftInstance);
        // Add required entity
        PatientProfile patientProfile;
        if (TestUtil.findAll(em, PatientProfile.class).isEmpty()) {
            patientProfile = PatientProfileResourceIT.createUpdatedEntity(em);
            em.persist(patientProfile);
            em.flush();
        } else {
            patientProfile = TestUtil.findAll(em, PatientProfile.class).get(0);
        }
        updatedWaitlistEntry.setProfile(patientProfile);
        return updatedWaitlistEntry;
    }

    @BeforeEach
    void initTest() {
        waitlistEntry = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedWaitlistEntry != null) {
            waitlistEntryRepository.delete(insertedWaitlistEntry);
            waitlistEntrySearchRepository.delete(insertedWaitlistEntry);
            insertedWaitlistEntry = null;
        }
    }

    @Test
    @Transactional
    void createWaitlistEntry() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);
        var returnedWaitlistEntryDTO = om.readValue(
            restWaitlistEntryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(waitlistEntryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WaitlistEntryDTO.class
        );

        // Validate the WaitlistEntry in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWaitlistEntry = waitlistEntryMapper.toEntity(returnedWaitlistEntryDTO);
        assertWaitlistEntryUpdatableFieldsEquals(returnedWaitlistEntry, getPersistedWaitlistEntry(returnedWaitlistEntry));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedWaitlistEntry = returnedWaitlistEntry;
    }

    @Test
    @Transactional
    void createWaitlistEntryWithExistingId() throws Exception {
        // Create the WaitlistEntry with an existing ID
        waitlistEntry.setId(1L);
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restWaitlistEntryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(waitlistEntryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPositionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        // set the field null
        waitlistEntry.setPosition(null);

        // Create the WaitlistEntry, which fails.
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        restWaitlistEntryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(waitlistEntryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        // set the field null
        waitlistEntry.setStatus(null);

        // Create the WaitlistEntry, which fails.
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        restWaitlistEntryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(waitlistEntryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllWaitlistEntries() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);

        // Get all the waitlistEntryList
        restWaitlistEntryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(waitlistEntry.getId().intValue())))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].offerExpiresAt").value(hasItem(DEFAULT_OFFER_EXPIRES_AT.toString())));
    }

    @Test
    @Transactional
    void getWaitlistEntry() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);

        // Get the waitlistEntry
        restWaitlistEntryMockMvc
            .perform(get(ENTITY_API_URL_ID, waitlistEntry.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(waitlistEntry.getId().intValue()))
            .andExpect(jsonPath("$.position").value(DEFAULT_POSITION))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.offerExpiresAt").value(DEFAULT_OFFER_EXPIRES_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingWaitlistEntry() throws Exception {
        // Get the waitlistEntry
        restWaitlistEntryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWaitlistEntry() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        waitlistEntrySearchRepository.save(waitlistEntry);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());

        // Update the waitlistEntry
        WaitlistEntry updatedWaitlistEntry = waitlistEntryRepository.findById(waitlistEntry.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWaitlistEntry are not directly saved in db
        em.detach(updatedWaitlistEntry);
        updatedWaitlistEntry.position(UPDATED_POSITION).status(UPDATED_STATUS).offerExpiresAt(UPDATED_OFFER_EXPIRES_AT);
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(updatedWaitlistEntry);

        restWaitlistEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, waitlistEntryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(waitlistEntryDTO))
            )
            .andExpect(status().isOk());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWaitlistEntryToMatchAllProperties(updatedWaitlistEntry);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<WaitlistEntry> waitlistEntrySearchList = Streamable.of(waitlistEntrySearchRepository.findAll()).toList();
                WaitlistEntry testWaitlistEntrySearch = waitlistEntrySearchList.get(searchDatabaseSizeAfter - 1);

                assertWaitlistEntryAllPropertiesEquals(testWaitlistEntrySearch, updatedWaitlistEntry);
            });
    }

    @Test
    @Transactional
    void putNonExistingWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, waitlistEntryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(waitlistEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(waitlistEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(waitlistEntryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateWaitlistEntryWithPatch() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the waitlistEntry using partial update
        WaitlistEntry partialUpdatedWaitlistEntry = new WaitlistEntry();
        partialUpdatedWaitlistEntry.setId(waitlistEntry.getId());

        partialUpdatedWaitlistEntry.offerExpiresAt(UPDATED_OFFER_EXPIRES_AT);

        restWaitlistEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWaitlistEntry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWaitlistEntry))
            )
            .andExpect(status().isOk());

        // Validate the WaitlistEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWaitlistEntryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedWaitlistEntry, waitlistEntry),
            getPersistedWaitlistEntry(waitlistEntry)
        );
    }

    @Test
    @Transactional
    void fullUpdateWaitlistEntryWithPatch() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the waitlistEntry using partial update
        WaitlistEntry partialUpdatedWaitlistEntry = new WaitlistEntry();
        partialUpdatedWaitlistEntry.setId(waitlistEntry.getId());

        partialUpdatedWaitlistEntry.position(UPDATED_POSITION).status(UPDATED_STATUS).offerExpiresAt(UPDATED_OFFER_EXPIRES_AT);

        restWaitlistEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWaitlistEntry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWaitlistEntry))
            )
            .andExpect(status().isOk());

        // Validate the WaitlistEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWaitlistEntryUpdatableFieldsEquals(partialUpdatedWaitlistEntry, getPersistedWaitlistEntry(partialUpdatedWaitlistEntry));
    }

    @Test
    @Transactional
    void patchNonExistingWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, waitlistEntryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(waitlistEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(waitlistEntryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWaitlistEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        waitlistEntry.setId(longCount.incrementAndGet());

        // Create the WaitlistEntry
        WaitlistEntryDTO waitlistEntryDTO = waitlistEntryMapper.toDto(waitlistEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWaitlistEntryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(waitlistEntryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WaitlistEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteWaitlistEntry() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);
        waitlistEntryRepository.save(waitlistEntry);
        waitlistEntrySearchRepository.save(waitlistEntry);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the waitlistEntry
        restWaitlistEntryMockMvc
            .perform(delete(ENTITY_API_URL_ID, waitlistEntry.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(waitlistEntrySearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchWaitlistEntry() throws Exception {
        // Initialize the database
        insertedWaitlistEntry = waitlistEntryRepository.saveAndFlush(waitlistEntry);
        waitlistEntrySearchRepository.save(waitlistEntry);

        // Search the waitlistEntry
        restWaitlistEntryMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + waitlistEntry.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(waitlistEntry.getId().intValue())))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].offerExpiresAt").value(hasItem(DEFAULT_OFFER_EXPIRES_AT.toString())));
    }

    protected long getRepositoryCount() {
        return waitlistEntryRepository.count();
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

    protected WaitlistEntry getPersistedWaitlistEntry(WaitlistEntry waitlistEntry) {
        return waitlistEntryRepository.findById(waitlistEntry.getId()).orElseThrow();
    }

    protected void assertPersistedWaitlistEntryToMatchAllProperties(WaitlistEntry expectedWaitlistEntry) {
        assertWaitlistEntryAllPropertiesEquals(expectedWaitlistEntry, getPersistedWaitlistEntry(expectedWaitlistEntry));
    }

    protected void assertPersistedWaitlistEntryToMatchUpdatableProperties(WaitlistEntry expectedWaitlistEntry) {
        assertWaitlistEntryAllUpdatablePropertiesEquals(expectedWaitlistEntry, getPersistedWaitlistEntry(expectedWaitlistEntry));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.DayCloseAsserts.*;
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
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.repository.DayCloseRepository;
import com.remotiex.clinicos.repository.search.DayCloseSearchRepository;
import com.remotiex.clinicos.service.DayCloseService;
import com.remotiex.clinicos.service.dto.DayCloseDTO;
import com.remotiex.clinicos.service.mapper.DayCloseMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link DayCloseResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DayCloseResourceIT {

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final BigDecimal DEFAULT_EXPECTED_CASH = new BigDecimal(1);
    private static final BigDecimal UPDATED_EXPECTED_CASH = new BigDecimal(2);

    private static final BigDecimal DEFAULT_COUNTED_CASH = new BigDecimal(1);
    private static final BigDecimal UPDATED_COUNTED_CASH = new BigDecimal(2);

    private static final BigDecimal DEFAULT_DISCREPANCY = new BigDecimal(1);
    private static final BigDecimal UPDATED_DISCREPANCY = new BigDecimal(2);

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/day-closes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/day-closes/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DayCloseRepository dayCloseRepository;

    @Mock
    private DayCloseRepository dayCloseRepositoryMock;

    @Autowired
    private DayCloseMapper dayCloseMapper;

    @Mock
    private DayCloseService dayCloseServiceMock;

    @Autowired
    private DayCloseSearchRepository dayCloseSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDayCloseMockMvc;

    private DayClose dayClose;

    private DayClose insertedDayClose;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DayClose createEntity(EntityManager em) {
        DayClose dayClose = new DayClose()
            .date(DEFAULT_DATE)
            .expectedCash(DEFAULT_EXPECTED_CASH)
            .countedCash(DEFAULT_COUNTED_CASH)
            .discrepancy(DEFAULT_DISCREPANCY)
            .note(DEFAULT_NOTE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        dayClose.setClinic(clinic);
        return dayClose;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DayClose createUpdatedEntity(EntityManager em) {
        DayClose updatedDayClose = new DayClose()
            .date(UPDATED_DATE)
            .expectedCash(UPDATED_EXPECTED_CASH)
            .countedCash(UPDATED_COUNTED_CASH)
            .discrepancy(UPDATED_DISCREPANCY)
            .note(UPDATED_NOTE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedDayClose.setClinic(clinic);
        return updatedDayClose;
    }

    @BeforeEach
    void initTest() {
        dayClose = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDayClose != null) {
            dayCloseRepository.delete(insertedDayClose);
            dayCloseSearchRepository.delete(insertedDayClose);
            insertedDayClose = null;
        }
    }

    @Test
    @Transactional
    void createDayClose() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);
        var returnedDayCloseDTO = om.readValue(
            restDayCloseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DayCloseDTO.class
        );

        // Validate the DayClose in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDayClose = dayCloseMapper.toEntity(returnedDayCloseDTO);
        assertDayCloseUpdatableFieldsEquals(returnedDayClose, getPersistedDayClose(returnedDayClose));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedDayClose = returnedDayClose;
    }

    @Test
    @Transactional
    void createDayCloseWithExistingId() throws Exception {
        // Create the DayClose with an existing ID
        dayClose.setId(1L);
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restDayCloseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        // set the field null
        dayClose.setDate(null);

        // Create the DayClose, which fails.
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        restDayCloseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkExpectedCashIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        // set the field null
        dayClose.setExpectedCash(null);

        // Create the DayClose, which fails.
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        restDayCloseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCountedCashIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        // set the field null
        dayClose.setCountedCash(null);

        // Create the DayClose, which fails.
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        restDayCloseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDiscrepancyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        // set the field null
        dayClose.setDiscrepancy(null);

        // Create the DayClose, which fails.
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        restDayCloseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllDayCloses() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);

        // Get all the dayCloseList
        restDayCloseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(dayClose.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].expectedCash").value(hasItem(sameNumber(DEFAULT_EXPECTED_CASH))))
            .andExpect(jsonPath("$.[*].countedCash").value(hasItem(sameNumber(DEFAULT_COUNTED_CASH))))
            .andExpect(jsonPath("$.[*].discrepancy").value(hasItem(sameNumber(DEFAULT_DISCREPANCY))))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDayClosesWithEagerRelationshipsIsEnabled() throws Exception {
        when(dayCloseServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDayCloseMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(dayCloseServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDayClosesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(dayCloseServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDayCloseMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(dayCloseRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDayClose() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);

        // Get the dayClose
        restDayCloseMockMvc
            .perform(get(ENTITY_API_URL_ID, dayClose.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(dayClose.getId().intValue()))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.expectedCash").value(sameNumber(DEFAULT_EXPECTED_CASH)))
            .andExpect(jsonPath("$.countedCash").value(sameNumber(DEFAULT_COUNTED_CASH)))
            .andExpect(jsonPath("$.discrepancy").value(sameNumber(DEFAULT_DISCREPANCY)))
            .andExpect(jsonPath("$.note").value(DEFAULT_NOTE));
    }

    @Test
    @Transactional
    void getNonExistingDayClose() throws Exception {
        // Get the dayClose
        restDayCloseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDayClose() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        dayCloseSearchRepository.save(dayClose);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());

        // Update the dayClose
        DayClose updatedDayClose = dayCloseRepository.findById(dayClose.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDayClose are not directly saved in db
        em.detach(updatedDayClose);
        updatedDayClose
            .date(UPDATED_DATE)
            .expectedCash(UPDATED_EXPECTED_CASH)
            .countedCash(UPDATED_COUNTED_CASH)
            .discrepancy(UPDATED_DISCREPANCY)
            .note(UPDATED_NOTE);
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(updatedDayClose);

        restDayCloseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dayCloseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dayCloseDTO))
            )
            .andExpect(status().isOk());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDayCloseToMatchAllProperties(updatedDayClose);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<DayClose> dayCloseSearchList = Streamable.of(dayCloseSearchRepository.findAll()).toList();
                DayClose testDayCloseSearch = dayCloseSearchList.get(searchDatabaseSizeAfter - 1);

                assertDayCloseAllPropertiesEquals(testDayCloseSearch, updatedDayClose);
            });
    }

    @Test
    @Transactional
    void putNonExistingDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dayCloseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dayCloseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dayCloseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateDayCloseWithPatch() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dayClose using partial update
        DayClose partialUpdatedDayClose = new DayClose();
        partialUpdatedDayClose.setId(dayClose.getId());

        partialUpdatedDayClose.discrepancy(UPDATED_DISCREPANCY);

        restDayCloseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDayClose.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDayClose))
            )
            .andExpect(status().isOk());

        // Validate the DayClose in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDayCloseUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedDayClose, dayClose), getPersistedDayClose(dayClose));
    }

    @Test
    @Transactional
    void fullUpdateDayCloseWithPatch() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dayClose using partial update
        DayClose partialUpdatedDayClose = new DayClose();
        partialUpdatedDayClose.setId(dayClose.getId());

        partialUpdatedDayClose
            .date(UPDATED_DATE)
            .expectedCash(UPDATED_EXPECTED_CASH)
            .countedCash(UPDATED_COUNTED_CASH)
            .discrepancy(UPDATED_DISCREPANCY)
            .note(UPDATED_NOTE);

        restDayCloseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDayClose.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDayClose))
            )
            .andExpect(status().isOk());

        // Validate the DayClose in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDayCloseUpdatableFieldsEquals(partialUpdatedDayClose, getPersistedDayClose(partialUpdatedDayClose));
    }

    @Test
    @Transactional
    void patchNonExistingDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, dayCloseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dayCloseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dayCloseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDayClose() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        dayClose.setId(longCount.incrementAndGet());

        // Create the DayClose
        DayCloseDTO dayCloseDTO = dayCloseMapper.toDto(dayClose);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDayCloseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(dayCloseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DayClose in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteDayClose() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);
        dayCloseRepository.save(dayClose);
        dayCloseSearchRepository.save(dayClose);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the dayClose
        restDayCloseMockMvc
            .perform(delete(ENTITY_API_URL_ID, dayClose.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(dayCloseSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchDayClose() throws Exception {
        // Initialize the database
        insertedDayClose = dayCloseRepository.saveAndFlush(dayClose);
        dayCloseSearchRepository.save(dayClose);

        // Search the dayClose
        restDayCloseMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + dayClose.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(dayClose.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].expectedCash").value(hasItem(sameNumber(DEFAULT_EXPECTED_CASH))))
            .andExpect(jsonPath("$.[*].countedCash").value(hasItem(sameNumber(DEFAULT_COUNTED_CASH))))
            .andExpect(jsonPath("$.[*].discrepancy").value(hasItem(sameNumber(DEFAULT_DISCREPANCY))))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));
    }

    protected long getRepositoryCount() {
        return dayCloseRepository.count();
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

    protected DayClose getPersistedDayClose(DayClose dayClose) {
        return dayCloseRepository.findById(dayClose.getId()).orElseThrow();
    }

    protected void assertPersistedDayCloseToMatchAllProperties(DayClose expectedDayClose) {
        assertDayCloseAllPropertiesEquals(expectedDayClose, getPersistedDayClose(expectedDayClose));
    }

    protected void assertPersistedDayCloseToMatchUpdatableProperties(DayClose expectedDayClose) {
        assertDayCloseAllUpdatablePropertiesEquals(expectedDayClose, getPersistedDayClose(expectedDayClose));
    }
}

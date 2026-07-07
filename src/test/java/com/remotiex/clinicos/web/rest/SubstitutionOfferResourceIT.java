package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.SubstitutionOfferAsserts.*;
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
import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.domain.SubstitutionOffer;
import com.remotiex.clinicos.domain.enumeration.SubstitutionResponse;
import com.remotiex.clinicos.repository.SubstitutionOfferRepository;
import com.remotiex.clinicos.repository.search.SubstitutionOfferSearchRepository;
import com.remotiex.clinicos.service.dto.SubstitutionOfferDTO;
import com.remotiex.clinicos.service.mapper.SubstitutionOfferMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link SubstitutionOfferResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SubstitutionOfferResourceIT {

    private static final BigDecimal DEFAULT_PRICE_DELTA = new BigDecimal(1);
    private static final BigDecimal UPDATED_PRICE_DELTA = new BigDecimal(2);

    private static final SubstitutionResponse DEFAULT_RESPONSE = SubstitutionResponse.PENDING;
    private static final SubstitutionResponse UPDATED_RESPONSE = SubstitutionResponse.STAY;

    private static final Instant DEFAULT_RESPONDED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESPONDED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/substitution-offers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/substitution-offers/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SubstitutionOfferRepository substitutionOfferRepository;

    @Autowired
    private SubstitutionOfferMapper substitutionOfferMapper;

    @Autowired
    private SubstitutionOfferSearchRepository substitutionOfferSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSubstitutionOfferMockMvc;

    private SubstitutionOffer substitutionOffer;

    private SubstitutionOffer insertedSubstitutionOffer;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SubstitutionOffer createEntity(EntityManager em) {
        SubstitutionOffer substitutionOffer = new SubstitutionOffer()
            .priceDelta(DEFAULT_PRICE_DELTA)
            .response(DEFAULT_RESPONSE)
            .respondedAt(DEFAULT_RESPONDED_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        substitutionOffer.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        substitutionOffer.setBooking(booking);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        substitutionOffer.setShiftInstance(shiftInstance);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        substitutionOffer.setSubstituteMember(clinicMember);
        return substitutionOffer;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SubstitutionOffer createUpdatedEntity(EntityManager em) {
        SubstitutionOffer updatedSubstitutionOffer = new SubstitutionOffer()
            .priceDelta(UPDATED_PRICE_DELTA)
            .response(UPDATED_RESPONSE)
            .respondedAt(UPDATED_RESPONDED_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedSubstitutionOffer.setClinic(clinic);
        // Add required entity
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            booking = BookingResourceIT.createUpdatedEntity(em);
            em.persist(booking);
            em.flush();
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        updatedSubstitutionOffer.setBooking(booking);
        // Add required entity
        ShiftInstance shiftInstance;
        if (TestUtil.findAll(em, ShiftInstance.class).isEmpty()) {
            shiftInstance = ShiftInstanceResourceIT.createUpdatedEntity(em);
            em.persist(shiftInstance);
            em.flush();
        } else {
            shiftInstance = TestUtil.findAll(em, ShiftInstance.class).get(0);
        }
        updatedSubstitutionOffer.setShiftInstance(shiftInstance);
        // Add required entity
        ClinicMember clinicMember;
        if (TestUtil.findAll(em, ClinicMember.class).isEmpty()) {
            clinicMember = ClinicMemberResourceIT.createUpdatedEntity(em);
            em.persist(clinicMember);
            em.flush();
        } else {
            clinicMember = TestUtil.findAll(em, ClinicMember.class).get(0);
        }
        updatedSubstitutionOffer.setSubstituteMember(clinicMember);
        return updatedSubstitutionOffer;
    }

    @BeforeEach
    void initTest() {
        substitutionOffer = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedSubstitutionOffer != null) {
            substitutionOfferRepository.delete(insertedSubstitutionOffer);
            substitutionOfferSearchRepository.delete(insertedSubstitutionOffer);
            insertedSubstitutionOffer = null;
        }
    }

    @Test
    @Transactional
    void createSubstitutionOffer() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);
        var returnedSubstitutionOfferDTO = om.readValue(
            restSubstitutionOfferMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(substitutionOfferDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SubstitutionOfferDTO.class
        );

        // Validate the SubstitutionOffer in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSubstitutionOffer = substitutionOfferMapper.toEntity(returnedSubstitutionOfferDTO);
        assertSubstitutionOfferUpdatableFieldsEquals(returnedSubstitutionOffer, getPersistedSubstitutionOffer(returnedSubstitutionOffer));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedSubstitutionOffer = returnedSubstitutionOffer;
    }

    @Test
    @Transactional
    void createSubstitutionOfferWithExistingId() throws Exception {
        // Create the SubstitutionOffer with an existing ID
        substitutionOffer.setId(1L);
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSubstitutionOfferMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(substitutionOfferDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkResponseIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        // set the field null
        substitutionOffer.setResponse(null);

        // Create the SubstitutionOffer, which fails.
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        restSubstitutionOfferMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(substitutionOfferDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSubstitutionOffers() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);

        // Get all the substitutionOfferList
        restSubstitutionOfferMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(substitutionOffer.getId().intValue())))
            .andExpect(jsonPath("$.[*].priceDelta").value(hasItem(sameNumber(DEFAULT_PRICE_DELTA))))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].respondedAt").value(hasItem(DEFAULT_RESPONDED_AT.toString())));
    }

    @Test
    @Transactional
    void getSubstitutionOffer() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);

        // Get the substitutionOffer
        restSubstitutionOfferMockMvc
            .perform(get(ENTITY_API_URL_ID, substitutionOffer.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(substitutionOffer.getId().intValue()))
            .andExpect(jsonPath("$.priceDelta").value(sameNumber(DEFAULT_PRICE_DELTA)))
            .andExpect(jsonPath("$.response").value(DEFAULT_RESPONSE.toString()))
            .andExpect(jsonPath("$.respondedAt").value(DEFAULT_RESPONDED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingSubstitutionOffer() throws Exception {
        // Get the substitutionOffer
        restSubstitutionOfferMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSubstitutionOffer() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        substitutionOfferSearchRepository.save(substitutionOffer);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());

        // Update the substitutionOffer
        SubstitutionOffer updatedSubstitutionOffer = substitutionOfferRepository.findById(substitutionOffer.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSubstitutionOffer are not directly saved in db
        em.detach(updatedSubstitutionOffer);
        updatedSubstitutionOffer.priceDelta(UPDATED_PRICE_DELTA).response(UPDATED_RESPONSE).respondedAt(UPDATED_RESPONDED_AT);
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(updatedSubstitutionOffer);

        restSubstitutionOfferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, substitutionOfferDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(substitutionOfferDTO))
            )
            .andExpect(status().isOk());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSubstitutionOfferToMatchAllProperties(updatedSubstitutionOffer);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SubstitutionOffer> substitutionOfferSearchList = Streamable.of(substitutionOfferSearchRepository.findAll()).toList();
                SubstitutionOffer testSubstitutionOfferSearch = substitutionOfferSearchList.get(searchDatabaseSizeAfter - 1);

                assertSubstitutionOfferAllPropertiesEquals(testSubstitutionOfferSearch, updatedSubstitutionOffer);
            });
    }

    @Test
    @Transactional
    void putNonExistingSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, substitutionOfferDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(substitutionOfferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(substitutionOfferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(substitutionOfferDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSubstitutionOfferWithPatch() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the substitutionOffer using partial update
        SubstitutionOffer partialUpdatedSubstitutionOffer = new SubstitutionOffer();
        partialUpdatedSubstitutionOffer.setId(substitutionOffer.getId());

        partialUpdatedSubstitutionOffer.priceDelta(UPDATED_PRICE_DELTA).response(UPDATED_RESPONSE).respondedAt(UPDATED_RESPONDED_AT);

        restSubstitutionOfferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSubstitutionOffer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSubstitutionOffer))
            )
            .andExpect(status().isOk());

        // Validate the SubstitutionOffer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSubstitutionOfferUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSubstitutionOffer, substitutionOffer),
            getPersistedSubstitutionOffer(substitutionOffer)
        );
    }

    @Test
    @Transactional
    void fullUpdateSubstitutionOfferWithPatch() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the substitutionOffer using partial update
        SubstitutionOffer partialUpdatedSubstitutionOffer = new SubstitutionOffer();
        partialUpdatedSubstitutionOffer.setId(substitutionOffer.getId());

        partialUpdatedSubstitutionOffer.priceDelta(UPDATED_PRICE_DELTA).response(UPDATED_RESPONSE).respondedAt(UPDATED_RESPONDED_AT);

        restSubstitutionOfferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSubstitutionOffer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSubstitutionOffer))
            )
            .andExpect(status().isOk());

        // Validate the SubstitutionOffer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSubstitutionOfferUpdatableFieldsEquals(
            partialUpdatedSubstitutionOffer,
            getPersistedSubstitutionOffer(partialUpdatedSubstitutionOffer)
        );
    }

    @Test
    @Transactional
    void patchNonExistingSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, substitutionOfferDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(substitutionOfferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(substitutionOfferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSubstitutionOffer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        substitutionOffer.setId(longCount.incrementAndGet());

        // Create the SubstitutionOffer
        SubstitutionOfferDTO substitutionOfferDTO = substitutionOfferMapper.toDto(substitutionOffer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSubstitutionOfferMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(substitutionOfferDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SubstitutionOffer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSubstitutionOffer() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);
        substitutionOfferRepository.save(substitutionOffer);
        substitutionOfferSearchRepository.save(substitutionOffer);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the substitutionOffer
        restSubstitutionOfferMockMvc
            .perform(delete(ENTITY_API_URL_ID, substitutionOffer.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(substitutionOfferSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSubstitutionOffer() throws Exception {
        // Initialize the database
        insertedSubstitutionOffer = substitutionOfferRepository.saveAndFlush(substitutionOffer);
        substitutionOfferSearchRepository.save(substitutionOffer);

        // Search the substitutionOffer
        restSubstitutionOfferMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + substitutionOffer.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(substitutionOffer.getId().intValue())))
            .andExpect(jsonPath("$.[*].priceDelta").value(hasItem(sameNumber(DEFAULT_PRICE_DELTA))))
            .andExpect(jsonPath("$.[*].response").value(hasItem(DEFAULT_RESPONSE.toString())))
            .andExpect(jsonPath("$.[*].respondedAt").value(hasItem(DEFAULT_RESPONDED_AT.toString())));
    }

    protected long getRepositoryCount() {
        return substitutionOfferRepository.count();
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

    protected SubstitutionOffer getPersistedSubstitutionOffer(SubstitutionOffer substitutionOffer) {
        return substitutionOfferRepository.findById(substitutionOffer.getId()).orElseThrow();
    }

    protected void assertPersistedSubstitutionOfferToMatchAllProperties(SubstitutionOffer expectedSubstitutionOffer) {
        assertSubstitutionOfferAllPropertiesEquals(expectedSubstitutionOffer, getPersistedSubstitutionOffer(expectedSubstitutionOffer));
    }

    protected void assertPersistedSubstitutionOfferToMatchUpdatableProperties(SubstitutionOffer expectedSubstitutionOffer) {
        assertSubstitutionOfferAllUpdatablePropertiesEquals(
            expectedSubstitutionOffer,
            getPersistedSubstitutionOffer(expectedSubstitutionOffer)
        );
    }
}

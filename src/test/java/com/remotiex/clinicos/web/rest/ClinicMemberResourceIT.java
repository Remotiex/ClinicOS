package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ClinicMemberAsserts.*;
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
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.MemberStatus;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import com.remotiex.clinicos.repository.search.ClinicMemberSearchRepository;
import com.remotiex.clinicos.service.ClinicMemberService;
import com.remotiex.clinicos.service.dto.ClinicMemberDTO;
import com.remotiex.clinicos.service.mapper.ClinicMemberMapper;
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
 * Integration tests for the {@link ClinicMemberResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ClinicMemberResourceIT {

    private static final MemberRole DEFAULT_ROLE = MemberRole.OWNER;
    private static final MemberRole UPDATED_ROLE = MemberRole.DOCTOR;

    private static final MemberStatus DEFAULT_STATUS = MemberStatus.ACTIVE;
    private static final MemberStatus UPDATED_STATUS = MemberStatus.DEACTIVATED;

    private static final String ENTITY_API_URL = "/api/clinic-members";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/clinic-members/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClinicMemberRepository clinicMemberRepository;

    @Mock
    private ClinicMemberRepository clinicMemberRepositoryMock;

    @Autowired
    private ClinicMemberMapper clinicMemberMapper;

    @Mock
    private ClinicMemberService clinicMemberServiceMock;

    @Autowired
    private ClinicMemberSearchRepository clinicMemberSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restClinicMemberMockMvc;

    private ClinicMember clinicMember;

    private ClinicMember insertedClinicMember;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicMember createEntity(EntityManager em) {
        ClinicMember clinicMember = new ClinicMember().role(DEFAULT_ROLE).status(DEFAULT_STATUS);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        clinicMember.setClinic(clinic);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        clinicMember.setUserProfile(userProfile);
        return clinicMember;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicMember createUpdatedEntity(EntityManager em) {
        ClinicMember updatedClinicMember = new ClinicMember().role(UPDATED_ROLE).status(UPDATED_STATUS);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedClinicMember.setClinic(clinic);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createUpdatedEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        updatedClinicMember.setUserProfile(userProfile);
        return updatedClinicMember;
    }

    @BeforeEach
    void initTest() {
        clinicMember = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedClinicMember != null) {
            clinicMemberRepository.delete(insertedClinicMember);
            clinicMemberSearchRepository.delete(insertedClinicMember);
            insertedClinicMember = null;
        }
    }

    @Test
    @Transactional
    void createClinicMember() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);
        var returnedClinicMemberDTO = om.readValue(
            restClinicMemberMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMemberDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ClinicMemberDTO.class
        );

        // Validate the ClinicMember in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedClinicMember = clinicMemberMapper.toEntity(returnedClinicMemberDTO);
        assertClinicMemberUpdatableFieldsEquals(returnedClinicMember, getPersistedClinicMember(returnedClinicMember));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedClinicMember = returnedClinicMember;
    }

    @Test
    @Transactional
    void createClinicMemberWithExistingId() throws Exception {
        // Create the ClinicMember with an existing ID
        clinicMember.setId(1L);
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restClinicMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMemberDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRoleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        // set the field null
        clinicMember.setRole(null);

        // Create the ClinicMember, which fails.
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        restClinicMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMemberDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        // set the field null
        clinicMember.setStatus(null);

        // Create the ClinicMember, which fails.
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        restClinicMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMemberDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllClinicMembers() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);

        // Get all the clinicMemberList
        restClinicMemberMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicMember.getId().intValue())))
            .andExpect(jsonPath("$.[*].role").value(hasItem(DEFAULT_ROLE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllClinicMembersWithEagerRelationshipsIsEnabled() throws Exception {
        when(clinicMemberServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restClinicMemberMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(clinicMemberServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllClinicMembersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(clinicMemberServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restClinicMemberMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(clinicMemberRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getClinicMember() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);

        // Get the clinicMember
        restClinicMemberMockMvc
            .perform(get(ENTITY_API_URL_ID, clinicMember.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(clinicMember.getId().intValue()))
            .andExpect(jsonPath("$.role").value(DEFAULT_ROLE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()));
    }

    @Test
    @Transactional
    void getNonExistingClinicMember() throws Exception {
        // Get the clinicMember
        restClinicMemberMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingClinicMember() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        clinicMemberSearchRepository.save(clinicMember);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());

        // Update the clinicMember
        ClinicMember updatedClinicMember = clinicMemberRepository.findById(clinicMember.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedClinicMember are not directly saved in db
        em.detach(updatedClinicMember);
        updatedClinicMember.role(UPDATED_ROLE).status(UPDATED_STATUS);
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(updatedClinicMember);

        restClinicMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicMemberDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMemberDTO))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedClinicMemberToMatchAllProperties(updatedClinicMember);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ClinicMember> clinicMemberSearchList = Streamable.of(clinicMemberSearchRepository.findAll()).toList();
                ClinicMember testClinicMemberSearch = clinicMemberSearchList.get(searchDatabaseSizeAfter - 1);

                assertClinicMemberAllPropertiesEquals(testClinicMemberSearch, updatedClinicMember);
            });
    }

    @Test
    @Transactional
    void putNonExistingClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicMemberDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMemberDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateClinicMemberWithPatch() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicMember using partial update
        ClinicMember partialUpdatedClinicMember = new ClinicMember();
        partialUpdatedClinicMember.setId(clinicMember.getId());

        restClinicMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicMember.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicMember))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMember in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicMemberUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedClinicMember, clinicMember),
            getPersistedClinicMember(clinicMember)
        );
    }

    @Test
    @Transactional
    void fullUpdateClinicMemberWithPatch() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicMember using partial update
        ClinicMember partialUpdatedClinicMember = new ClinicMember();
        partialUpdatedClinicMember.setId(clinicMember.getId());

        partialUpdatedClinicMember.role(UPDATED_ROLE).status(UPDATED_STATUS);

        restClinicMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicMember.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicMember))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMember in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicMemberUpdatableFieldsEquals(partialUpdatedClinicMember, getPersistedClinicMember(partialUpdatedClinicMember));
    }

    @Test
    @Transactional
    void patchNonExistingClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, clinicMemberDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamClinicMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        clinicMember.setId(longCount.incrementAndGet());

        // Create the ClinicMember
        ClinicMemberDTO clinicMemberDTO = clinicMemberMapper.toDto(clinicMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMemberMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(clinicMemberDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteClinicMember() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);
        clinicMemberRepository.save(clinicMember);
        clinicMemberSearchRepository.save(clinicMember);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the clinicMember
        restClinicMemberMockMvc
            .perform(delete(ENTITY_API_URL_ID, clinicMember.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMemberSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchClinicMember() throws Exception {
        // Initialize the database
        insertedClinicMember = clinicMemberRepository.saveAndFlush(clinicMember);
        clinicMemberSearchRepository.save(clinicMember);

        // Search the clinicMember
        restClinicMemberMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + clinicMember.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicMember.getId().intValue())))
            .andExpect(jsonPath("$.[*].role").value(hasItem(DEFAULT_ROLE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())));
    }

    protected long getRepositoryCount() {
        return clinicMemberRepository.count();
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

    protected ClinicMember getPersistedClinicMember(ClinicMember clinicMember) {
        return clinicMemberRepository.findById(clinicMember.getId()).orElseThrow();
    }

    protected void assertPersistedClinicMemberToMatchAllProperties(ClinicMember expectedClinicMember) {
        assertClinicMemberAllPropertiesEquals(expectedClinicMember, getPersistedClinicMember(expectedClinicMember));
    }

    protected void assertPersistedClinicMemberToMatchUpdatableProperties(ClinicMember expectedClinicMember) {
        assertClinicMemberAllUpdatablePropertiesEquals(expectedClinicMember, getPersistedClinicMember(expectedClinicMember));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.LedgerAccountAsserts.*;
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
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.enumeration.LedgerAccountType;
import com.remotiex.clinicos.repository.LedgerAccountRepository;
import com.remotiex.clinicos.repository.search.LedgerAccountSearchRepository;
import com.remotiex.clinicos.service.LedgerAccountService;
import com.remotiex.clinicos.service.dto.LedgerAccountDTO;
import com.remotiex.clinicos.service.mapper.LedgerAccountMapper;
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
 * Integration tests for the {@link LedgerAccountResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class LedgerAccountResourceIT {

    private static final LedgerAccountType DEFAULT_TYPE = LedgerAccountType.CLINIC_CASH;
    private static final LedgerAccountType UPDATED_TYPE = LedgerAccountType.CLINIC_REVENUE;

    private static final String ENTITY_API_URL = "/api/ledger-accounts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/ledger-accounts/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LedgerAccountRepository ledgerAccountRepository;

    @Mock
    private LedgerAccountRepository ledgerAccountRepositoryMock;

    @Autowired
    private LedgerAccountMapper ledgerAccountMapper;

    @Mock
    private LedgerAccountService ledgerAccountServiceMock;

    @Autowired
    private LedgerAccountSearchRepository ledgerAccountSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLedgerAccountMockMvc;

    private LedgerAccount ledgerAccount;

    private LedgerAccount insertedLedgerAccount;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerAccount createEntity(EntityManager em) {
        LedgerAccount ledgerAccount = new LedgerAccount().type(DEFAULT_TYPE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        ledgerAccount.setClinic(clinic);
        return ledgerAccount;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LedgerAccount createUpdatedEntity(EntityManager em) {
        LedgerAccount updatedLedgerAccount = new LedgerAccount().type(UPDATED_TYPE);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedLedgerAccount.setClinic(clinic);
        return updatedLedgerAccount;
    }

    @BeforeEach
    void initTest() {
        ledgerAccount = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedLedgerAccount != null) {
            ledgerAccountRepository.delete(insertedLedgerAccount);
            ledgerAccountSearchRepository.delete(insertedLedgerAccount);
            insertedLedgerAccount = null;
        }
    }

    @Test
    @Transactional
    void createLedgerAccount() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);
        var returnedLedgerAccountDTO = om.readValue(
            restLedgerAccountMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerAccountDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LedgerAccountDTO.class
        );

        // Validate the LedgerAccount in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLedgerAccount = ledgerAccountMapper.toEntity(returnedLedgerAccountDTO);
        assertLedgerAccountUpdatableFieldsEquals(returnedLedgerAccount, getPersistedLedgerAccount(returnedLedgerAccount));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedLedgerAccount = returnedLedgerAccount;
    }

    @Test
    @Transactional
    void createLedgerAccountWithExistingId() throws Exception {
        // Create the LedgerAccount with an existing ID
        ledgerAccount.setId(1L);
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restLedgerAccountMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerAccountDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        // set the field null
        ledgerAccount.setType(null);

        // Create the LedgerAccount, which fails.
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        restLedgerAccountMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerAccountDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllLedgerAccounts() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);

        // Get all the ledgerAccountList
        restLedgerAccountMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerAccount.getId().intValue())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLedgerAccountsWithEagerRelationshipsIsEnabled() throws Exception {
        when(ledgerAccountServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLedgerAccountMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(ledgerAccountServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLedgerAccountsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(ledgerAccountServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLedgerAccountMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(ledgerAccountRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getLedgerAccount() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);

        // Get the ledgerAccount
        restLedgerAccountMockMvc
            .perform(get(ENTITY_API_URL_ID, ledgerAccount.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ledgerAccount.getId().intValue()))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingLedgerAccount() throws Exception {
        // Get the ledgerAccount
        restLedgerAccountMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLedgerAccount() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        ledgerAccountSearchRepository.save(ledgerAccount);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());

        // Update the ledgerAccount
        LedgerAccount updatedLedgerAccount = ledgerAccountRepository.findById(ledgerAccount.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLedgerAccount are not directly saved in db
        em.detach(updatedLedgerAccount);
        updatedLedgerAccount.type(UPDATED_TYPE);
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(updatedLedgerAccount);

        restLedgerAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerAccountDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerAccountDTO))
            )
            .andExpect(status().isOk());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLedgerAccountToMatchAllProperties(updatedLedgerAccount);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<LedgerAccount> ledgerAccountSearchList = Streamable.of(ledgerAccountSearchRepository.findAll()).toList();
                LedgerAccount testLedgerAccountSearch = ledgerAccountSearchList.get(searchDatabaseSizeAfter - 1);

                assertLedgerAccountAllPropertiesEquals(testLedgerAccountSearch, updatedLedgerAccount);
            });
    }

    @Test
    @Transactional
    void putNonExistingLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ledgerAccountDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ledgerAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ledgerAccountDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateLedgerAccountWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerAccount using partial update
        LedgerAccount partialUpdatedLedgerAccount = new LedgerAccount();
        partialUpdatedLedgerAccount.setId(ledgerAccount.getId());

        restLedgerAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerAccount.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerAccount))
            )
            .andExpect(status().isOk());

        // Validate the LedgerAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerAccountUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLedgerAccount, ledgerAccount),
            getPersistedLedgerAccount(ledgerAccount)
        );
    }

    @Test
    @Transactional
    void fullUpdateLedgerAccountWithPatch() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ledgerAccount using partial update
        LedgerAccount partialUpdatedLedgerAccount = new LedgerAccount();
        partialUpdatedLedgerAccount.setId(ledgerAccount.getId());

        partialUpdatedLedgerAccount.type(UPDATED_TYPE);

        restLedgerAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLedgerAccount.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLedgerAccount))
            )
            .andExpect(status().isOk());

        // Validate the LedgerAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLedgerAccountUpdatableFieldsEquals(partialUpdatedLedgerAccount, getPersistedLedgerAccount(partialUpdatedLedgerAccount));
    }

    @Test
    @Transactional
    void patchNonExistingLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ledgerAccountDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ledgerAccountDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLedgerAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        ledgerAccount.setId(longCount.incrementAndGet());

        // Create the LedgerAccount
        LedgerAccountDTO ledgerAccountDTO = ledgerAccountMapper.toDto(ledgerAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLedgerAccountMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(ledgerAccountDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LedgerAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteLedgerAccount() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);
        ledgerAccountRepository.save(ledgerAccount);
        ledgerAccountSearchRepository.save(ledgerAccount);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ledgerAccount
        restLedgerAccountMockMvc
            .perform(delete(ENTITY_API_URL_ID, ledgerAccount.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ledgerAccountSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchLedgerAccount() throws Exception {
        // Initialize the database
        insertedLedgerAccount = ledgerAccountRepository.saveAndFlush(ledgerAccount);
        ledgerAccountSearchRepository.save(ledgerAccount);

        // Search the ledgerAccount
        restLedgerAccountMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ledgerAccount.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ledgerAccount.getId().intValue())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));
    }

    protected long getRepositoryCount() {
        return ledgerAccountRepository.count();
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

    protected LedgerAccount getPersistedLedgerAccount(LedgerAccount ledgerAccount) {
        return ledgerAccountRepository.findById(ledgerAccount.getId()).orElseThrow();
    }

    protected void assertPersistedLedgerAccountToMatchAllProperties(LedgerAccount expectedLedgerAccount) {
        assertLedgerAccountAllPropertiesEquals(expectedLedgerAccount, getPersistedLedgerAccount(expectedLedgerAccount));
    }

    protected void assertPersistedLedgerAccountToMatchUpdatableProperties(LedgerAccount expectedLedgerAccount) {
        assertLedgerAccountAllUpdatablePropertiesEquals(expectedLedgerAccount, getPersistedLedgerAccount(expectedLedgerAccount));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ServiceItemAsserts.*;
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
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.enumeration.ServiceKind;
import com.remotiex.clinicos.repository.ServiceItemRepository;
import com.remotiex.clinicos.repository.search.ServiceItemSearchRepository;
import com.remotiex.clinicos.service.ServiceItemService;
import com.remotiex.clinicos.service.dto.ServiceItemDTO;
import com.remotiex.clinicos.service.mapper.ServiceItemMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link ServiceItemResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ServiceItemResourceIT {

    private static final ServiceKind DEFAULT_KIND = ServiceKind.KASHF;
    private static final ServiceKind UPDATED_KIND = ServiceKind.ESTESHARA;

    private static final String DEFAULT_NAME_AR = "AAAAAAAAAA";
    private static final String UPDATED_NAME_AR = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE = new BigDecimal(1);

    private static final Integer DEFAULT_FOLLOWUP_WINDOW_DAYS = 0;
    private static final Integer UPDATED_FOLLOWUP_WINDOW_DAYS = 1;

    private static final BigDecimal DEFAULT_FOLLOWUP_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_FOLLOWUP_PRICE = new BigDecimal(1);

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/service-items";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/service-items/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ServiceItemRepository serviceItemRepository;

    @Mock
    private ServiceItemRepository serviceItemRepositoryMock;

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @Mock
    private ServiceItemService serviceItemServiceMock;

    @Autowired
    private ServiceItemSearchRepository serviceItemSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restServiceItemMockMvc;

    private ServiceItem serviceItem;

    private ServiceItem insertedServiceItem;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ServiceItem createEntity(EntityManager em) {
        ServiceItem serviceItem = new ServiceItem()
            .kind(DEFAULT_KIND)
            .nameAr(DEFAULT_NAME_AR)
            .price(DEFAULT_PRICE)
            .followupWindowDays(DEFAULT_FOLLOWUP_WINDOW_DAYS)
            .followupPrice(DEFAULT_FOLLOWUP_PRICE)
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
        serviceItem.setClinic(clinic);
        return serviceItem;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ServiceItem createUpdatedEntity(EntityManager em) {
        ServiceItem updatedServiceItem = new ServiceItem()
            .kind(UPDATED_KIND)
            .nameAr(UPDATED_NAME_AR)
            .price(UPDATED_PRICE)
            .followupWindowDays(UPDATED_FOLLOWUP_WINDOW_DAYS)
            .followupPrice(UPDATED_FOLLOWUP_PRICE)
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
        updatedServiceItem.setClinic(clinic);
        return updatedServiceItem;
    }

    @BeforeEach
    void initTest() {
        serviceItem = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedServiceItem != null) {
            serviceItemRepository.delete(insertedServiceItem);
            serviceItemSearchRepository.delete(insertedServiceItem);
            insertedServiceItem = null;
        }
    }

    @Test
    @Transactional
    void createServiceItem() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);
        var returnedServiceItemDTO = om.readValue(
            restServiceItemMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ServiceItemDTO.class
        );

        // Validate the ServiceItem in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedServiceItem = serviceItemMapper.toEntity(returnedServiceItemDTO);
        assertServiceItemUpdatableFieldsEquals(returnedServiceItem, getPersistedServiceItem(returnedServiceItem));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedServiceItem = returnedServiceItem;
    }

    @Test
    @Transactional
    void createServiceItemWithExistingId() throws Exception {
        // Create the ServiceItem with an existing ID
        serviceItem.setId(1L);
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restServiceItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkKindIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        // set the field null
        serviceItem.setKind(null);

        // Create the ServiceItem, which fails.
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        restServiceItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNameArIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        // set the field null
        serviceItem.setNameAr(null);

        // Create the ServiceItem, which fails.
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        restServiceItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        // set the field null
        serviceItem.setPrice(null);

        // Create the ServiceItem, which fails.
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        restServiceItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        // set the field null
        serviceItem.setActive(null);

        // Create the ServiceItem, which fails.
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        restServiceItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllServiceItems() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);

        // Get all the serviceItemList
        restServiceItemMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(serviceItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].nameAr").value(hasItem(DEFAULT_NAME_AR)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].followupWindowDays").value(hasItem(DEFAULT_FOLLOWUP_WINDOW_DAYS)))
            .andExpect(jsonPath("$.[*].followupPrice").value(hasItem(sameNumber(DEFAULT_FOLLOWUP_PRICE))))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllServiceItemsWithEagerRelationshipsIsEnabled() throws Exception {
        when(serviceItemServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restServiceItemMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(serviceItemServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllServiceItemsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(serviceItemServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restServiceItemMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(serviceItemRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getServiceItem() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);

        // Get the serviceItem
        restServiceItemMockMvc
            .perform(get(ENTITY_API_URL_ID, serviceItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(serviceItem.getId().intValue()))
            .andExpect(jsonPath("$.kind").value(DEFAULT_KIND.toString()))
            .andExpect(jsonPath("$.nameAr").value(DEFAULT_NAME_AR))
            .andExpect(jsonPath("$.price").value(sameNumber(DEFAULT_PRICE)))
            .andExpect(jsonPath("$.followupWindowDays").value(DEFAULT_FOLLOWUP_WINDOW_DAYS))
            .andExpect(jsonPath("$.followupPrice").value(sameNumber(DEFAULT_FOLLOWUP_PRICE)))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE));
    }

    @Test
    @Transactional
    void getNonExistingServiceItem() throws Exception {
        // Get the serviceItem
        restServiceItemMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingServiceItem() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceItemSearchRepository.save(serviceItem);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());

        // Update the serviceItem
        ServiceItem updatedServiceItem = serviceItemRepository.findById(serviceItem.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedServiceItem are not directly saved in db
        em.detach(updatedServiceItem);
        updatedServiceItem
            .kind(UPDATED_KIND)
            .nameAr(UPDATED_NAME_AR)
            .price(UPDATED_PRICE)
            .followupWindowDays(UPDATED_FOLLOWUP_WINDOW_DAYS)
            .followupPrice(UPDATED_FOLLOWUP_PRICE)
            .active(UPDATED_ACTIVE);
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(updatedServiceItem);

        restServiceItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, serviceItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceItemDTO))
            )
            .andExpect(status().isOk());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedServiceItemToMatchAllProperties(updatedServiceItem);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ServiceItem> serviceItemSearchList = Streamable.of(serviceItemSearchRepository.findAll()).toList();
                ServiceItem testServiceItemSearch = serviceItemSearchList.get(searchDatabaseSizeAfter - 1);

                assertServiceItemAllPropertiesEquals(testServiceItemSearch, updatedServiceItem);
            });
    }

    @Test
    @Transactional
    void putNonExistingServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, serviceItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateServiceItemWithPatch() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the serviceItem using partial update
        ServiceItem partialUpdatedServiceItem = new ServiceItem();
        partialUpdatedServiceItem.setId(serviceItem.getId());

        partialUpdatedServiceItem.price(UPDATED_PRICE).followupWindowDays(UPDATED_FOLLOWUP_WINDOW_DAYS).active(UPDATED_ACTIVE);

        restServiceItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedServiceItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedServiceItem))
            )
            .andExpect(status().isOk());

        // Validate the ServiceItem in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertServiceItemUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedServiceItem, serviceItem),
            getPersistedServiceItem(serviceItem)
        );
    }

    @Test
    @Transactional
    void fullUpdateServiceItemWithPatch() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the serviceItem using partial update
        ServiceItem partialUpdatedServiceItem = new ServiceItem();
        partialUpdatedServiceItem.setId(serviceItem.getId());

        partialUpdatedServiceItem
            .kind(UPDATED_KIND)
            .nameAr(UPDATED_NAME_AR)
            .price(UPDATED_PRICE)
            .followupWindowDays(UPDATED_FOLLOWUP_WINDOW_DAYS)
            .followupPrice(UPDATED_FOLLOWUP_PRICE)
            .active(UPDATED_ACTIVE);

        restServiceItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedServiceItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedServiceItem))
            )
            .andExpect(status().isOk());

        // Validate the ServiceItem in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertServiceItemUpdatableFieldsEquals(partialUpdatedServiceItem, getPersistedServiceItem(partialUpdatedServiceItem));
    }

    @Test
    @Transactional
    void patchNonExistingServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, serviceItemDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(serviceItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(serviceItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamServiceItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        serviceItem.setId(longCount.incrementAndGet());

        // Create the ServiceItem
        ServiceItemDTO serviceItemDTO = serviceItemMapper.toDto(serviceItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceItemMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(serviceItemDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ServiceItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteServiceItem() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);
        serviceItemRepository.save(serviceItem);
        serviceItemSearchRepository.save(serviceItem);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the serviceItem
        restServiceItemMockMvc
            .perform(delete(ENTITY_API_URL_ID, serviceItem.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(serviceItemSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchServiceItem() throws Exception {
        // Initialize the database
        insertedServiceItem = serviceItemRepository.saveAndFlush(serviceItem);
        serviceItemSearchRepository.save(serviceItem);

        // Search the serviceItem
        restServiceItemMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + serviceItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(serviceItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].nameAr").value(hasItem(DEFAULT_NAME_AR)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].followupWindowDays").value(hasItem(DEFAULT_FOLLOWUP_WINDOW_DAYS)))
            .andExpect(jsonPath("$.[*].followupPrice").value(hasItem(sameNumber(DEFAULT_FOLLOWUP_PRICE))))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    protected long getRepositoryCount() {
        return serviceItemRepository.count();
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

    protected ServiceItem getPersistedServiceItem(ServiceItem serviceItem) {
        return serviceItemRepository.findById(serviceItem.getId()).orElseThrow();
    }

    protected void assertPersistedServiceItemToMatchAllProperties(ServiceItem expectedServiceItem) {
        assertServiceItemAllPropertiesEquals(expectedServiceItem, getPersistedServiceItem(expectedServiceItem));
    }

    protected void assertPersistedServiceItemToMatchUpdatableProperties(ServiceItem expectedServiceItem) {
        assertServiceItemAllUpdatablePropertiesEquals(expectedServiceItem, getPersistedServiceItem(expectedServiceItem));
    }
}

package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ClinicMessageAsserts.*;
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
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.enumeration.MessageChannel;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import com.remotiex.clinicos.repository.ClinicMessageRepository;
import com.remotiex.clinicos.repository.search.ClinicMessageSearchRepository;
import com.remotiex.clinicos.service.dto.ClinicMessageDTO;
import com.remotiex.clinicos.service.mapper.ClinicMessageMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link ClinicMessageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ClinicMessageResourceIT {

    private static final MessageChannel DEFAULT_CHANNEL = MessageChannel.SMS;
    private static final MessageChannel UPDATED_CHANNEL = MessageChannel.WHATSAPP_API;

    private static final String DEFAULT_PURPOSE = "AAAAAAAAAA";
    private static final String UPDATED_PURPOSE = "BBBBBBBBBB";

    private static final String DEFAULT_TO_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_TO_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_TEMPLATE_KEY = "AAAAAAAAAA";
    private static final String UPDATED_TEMPLATE_KEY = "BBBBBBBBBB";

    private static final String DEFAULT_PARAMS_JSON = "AAAAAAAAAA";
    private static final String UPDATED_PARAMS_JSON = "BBBBBBBBBB";

    private static final MessageStatus DEFAULT_STATUS = MessageStatus.COMPOSED;
    private static final MessageStatus UPDATED_STATUS = MessageStatus.QUEUED;

    private static final BigDecimal DEFAULT_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_COST = new BigDecimal(1);
    private static final BigDecimal SMALLER_COST = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/clinic-messages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/clinic-messages/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClinicMessageRepository clinicMessageRepository;

    @Autowired
    private ClinicMessageMapper clinicMessageMapper;

    @Autowired
    private ClinicMessageSearchRepository clinicMessageSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restClinicMessageMockMvc;

    private ClinicMessage clinicMessage;

    private ClinicMessage insertedClinicMessage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicMessage createEntity(EntityManager em) {
        ClinicMessage clinicMessage = new ClinicMessage()
            .channel(DEFAULT_CHANNEL)
            .purpose(DEFAULT_PURPOSE)
            .toPhone(DEFAULT_TO_PHONE)
            .templateKey(DEFAULT_TEMPLATE_KEY)
            .paramsJson(DEFAULT_PARAMS_JSON)
            .status(DEFAULT_STATUS)
            .cost(DEFAULT_COST);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        clinicMessage.setClinic(clinic);
        return clinicMessage;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ClinicMessage createUpdatedEntity(EntityManager em) {
        ClinicMessage updatedClinicMessage = new ClinicMessage()
            .channel(UPDATED_CHANNEL)
            .purpose(UPDATED_PURPOSE)
            .toPhone(UPDATED_TO_PHONE)
            .templateKey(UPDATED_TEMPLATE_KEY)
            .paramsJson(UPDATED_PARAMS_JSON)
            .status(UPDATED_STATUS)
            .cost(UPDATED_COST);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedClinicMessage.setClinic(clinic);
        return updatedClinicMessage;
    }

    @BeforeEach
    void initTest() {
        clinicMessage = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedClinicMessage != null) {
            clinicMessageRepository.delete(insertedClinicMessage);
            clinicMessageSearchRepository.delete(insertedClinicMessage);
            insertedClinicMessage = null;
        }
    }

    @Test
    @Transactional
    void createClinicMessage() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);
        var returnedClinicMessageDTO = om.readValue(
            restClinicMessageMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ClinicMessageDTO.class
        );

        // Validate the ClinicMessage in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedClinicMessage = clinicMessageMapper.toEntity(returnedClinicMessageDTO);
        assertClinicMessageUpdatableFieldsEquals(returnedClinicMessage, getPersistedClinicMessage(returnedClinicMessage));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedClinicMessage = returnedClinicMessage;
    }

    @Test
    @Transactional
    void createClinicMessageWithExistingId() throws Exception {
        // Create the ClinicMessage with an existing ID
        clinicMessage.setId(1L);
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkChannelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // set the field null
        clinicMessage.setChannel(null);

        // Create the ClinicMessage, which fails.
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPurposeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // set the field null
        clinicMessage.setPurpose(null);

        // Create the ClinicMessage, which fails.
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkToPhoneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // set the field null
        clinicMessage.setToPhone(null);

        // Create the ClinicMessage, which fails.
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // set the field null
        clinicMessage.setStatus(null);

        // Create the ClinicMessage, which fails.
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCostIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        // set the field null
        clinicMessage.setCost(null);

        // Create the ClinicMessage, which fails.
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        restClinicMessageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllClinicMessages() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL.toString())))
            .andExpect(jsonPath("$.[*].purpose").value(hasItem(DEFAULT_PURPOSE)))
            .andExpect(jsonPath("$.[*].toPhone").value(hasItem(DEFAULT_TO_PHONE)))
            .andExpect(jsonPath("$.[*].templateKey").value(hasItem(DEFAULT_TEMPLATE_KEY)))
            .andExpect(jsonPath("$.[*].paramsJson").value(hasItem(DEFAULT_PARAMS_JSON)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].cost").value(hasItem(sameNumber(DEFAULT_COST))));
    }

    @Test
    @Transactional
    void getClinicMessage() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get the clinicMessage
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL_ID, clinicMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(clinicMessage.getId().intValue()))
            .andExpect(jsonPath("$.channel").value(DEFAULT_CHANNEL.toString()))
            .andExpect(jsonPath("$.purpose").value(DEFAULT_PURPOSE))
            .andExpect(jsonPath("$.toPhone").value(DEFAULT_TO_PHONE))
            .andExpect(jsonPath("$.templateKey").value(DEFAULT_TEMPLATE_KEY))
            .andExpect(jsonPath("$.paramsJson").value(DEFAULT_PARAMS_JSON))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.cost").value(sameNumber(DEFAULT_COST)));
    }

    @Test
    @Transactional
    void getClinicMessagesByIdFiltering() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        Long id = clinicMessage.getId();

        defaultClinicMessageFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultClinicMessageFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultClinicMessageFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByChannelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where channel equals to
        defaultClinicMessageFiltering("channel.equals=" + DEFAULT_CHANNEL, "channel.equals=" + UPDATED_CHANNEL);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByChannelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where channel in
        defaultClinicMessageFiltering("channel.in=" + DEFAULT_CHANNEL + "," + UPDATED_CHANNEL, "channel.in=" + UPDATED_CHANNEL);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByChannelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where channel is not null
        defaultClinicMessageFiltering("channel.specified=true", "channel.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByPurposeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where purpose equals to
        defaultClinicMessageFiltering("purpose.equals=" + DEFAULT_PURPOSE, "purpose.equals=" + UPDATED_PURPOSE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByPurposeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where purpose in
        defaultClinicMessageFiltering("purpose.in=" + DEFAULT_PURPOSE + "," + UPDATED_PURPOSE, "purpose.in=" + UPDATED_PURPOSE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByPurposeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where purpose is not null
        defaultClinicMessageFiltering("purpose.specified=true", "purpose.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByPurposeContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where purpose contains
        defaultClinicMessageFiltering("purpose.contains=" + DEFAULT_PURPOSE, "purpose.contains=" + UPDATED_PURPOSE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByPurposeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where purpose does not contain
        defaultClinicMessageFiltering("purpose.doesNotContain=" + UPDATED_PURPOSE, "purpose.doesNotContain=" + DEFAULT_PURPOSE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByToPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where toPhone equals to
        defaultClinicMessageFiltering("toPhone.equals=" + DEFAULT_TO_PHONE, "toPhone.equals=" + UPDATED_TO_PHONE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByToPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where toPhone in
        defaultClinicMessageFiltering("toPhone.in=" + DEFAULT_TO_PHONE + "," + UPDATED_TO_PHONE, "toPhone.in=" + UPDATED_TO_PHONE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByToPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where toPhone is not null
        defaultClinicMessageFiltering("toPhone.specified=true", "toPhone.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByToPhoneContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where toPhone contains
        defaultClinicMessageFiltering("toPhone.contains=" + DEFAULT_TO_PHONE, "toPhone.contains=" + UPDATED_TO_PHONE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByToPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where toPhone does not contain
        defaultClinicMessageFiltering("toPhone.doesNotContain=" + UPDATED_TO_PHONE, "toPhone.doesNotContain=" + DEFAULT_TO_PHONE);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByTemplateKeyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where templateKey equals to
        defaultClinicMessageFiltering("templateKey.equals=" + DEFAULT_TEMPLATE_KEY, "templateKey.equals=" + UPDATED_TEMPLATE_KEY);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByTemplateKeyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where templateKey in
        defaultClinicMessageFiltering(
            "templateKey.in=" + DEFAULT_TEMPLATE_KEY + "," + UPDATED_TEMPLATE_KEY,
            "templateKey.in=" + UPDATED_TEMPLATE_KEY
        );
    }

    @Test
    @Transactional
    void getAllClinicMessagesByTemplateKeyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where templateKey is not null
        defaultClinicMessageFiltering("templateKey.specified=true", "templateKey.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByTemplateKeyContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where templateKey contains
        defaultClinicMessageFiltering("templateKey.contains=" + DEFAULT_TEMPLATE_KEY, "templateKey.contains=" + UPDATED_TEMPLATE_KEY);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByTemplateKeyNotContainsSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where templateKey does not contain
        defaultClinicMessageFiltering(
            "templateKey.doesNotContain=" + UPDATED_TEMPLATE_KEY,
            "templateKey.doesNotContain=" + DEFAULT_TEMPLATE_KEY
        );
    }

    @Test
    @Transactional
    void getAllClinicMessagesByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where status equals to
        defaultClinicMessageFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where status in
        defaultClinicMessageFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where status is not null
        defaultClinicMessageFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost equals to
        defaultClinicMessageFiltering("cost.equals=" + DEFAULT_COST, "cost.equals=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsInShouldWork() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost in
        defaultClinicMessageFiltering("cost.in=" + DEFAULT_COST + "," + UPDATED_COST, "cost.in=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost is not null
        defaultClinicMessageFiltering("cost.specified=true", "cost.specified=false");
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost is greater than or equal to
        defaultClinicMessageFiltering("cost.greaterThanOrEqual=" + DEFAULT_COST, "cost.greaterThanOrEqual=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost is less than or equal to
        defaultClinicMessageFiltering("cost.lessThanOrEqual=" + DEFAULT_COST, "cost.lessThanOrEqual=" + SMALLER_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost is less than
        defaultClinicMessageFiltering("cost.lessThan=" + UPDATED_COST, "cost.lessThan=" + DEFAULT_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByCostIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        // Get all the clinicMessageList where cost is greater than
        defaultClinicMessageFiltering("cost.greaterThan=" + SMALLER_COST, "cost.greaterThan=" + DEFAULT_COST);
    }

    @Test
    @Transactional
    void getAllClinicMessagesByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinicMessageRepository.saveAndFlush(clinicMessage);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        clinicMessage.setClinic(clinic);
        clinicMessageRepository.saveAndFlush(clinicMessage);
        Long clinicId = clinic.getId();
        // Get all the clinicMessageList where clinic equals to clinicId
        defaultClinicMessageShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the clinicMessageList where clinic equals to (clinicId + 1)
        defaultClinicMessageShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllClinicMessagesByBookingIsEqualToSomething() throws Exception {
        Booking booking;
        if (TestUtil.findAll(em, Booking.class).isEmpty()) {
            clinicMessageRepository.saveAndFlush(clinicMessage);
            booking = BookingResourceIT.createEntity(em);
        } else {
            booking = TestUtil.findAll(em, Booking.class).get(0);
        }
        em.persist(booking);
        em.flush();
        clinicMessage.setBooking(booking);
        clinicMessageRepository.saveAndFlush(clinicMessage);
        Long bookingId = booking.getId();
        // Get all the clinicMessageList where booking equals to bookingId
        defaultClinicMessageShouldBeFound("bookingId.equals=" + bookingId);

        // Get all the clinicMessageList where booking equals to (bookingId + 1)
        defaultClinicMessageShouldNotBeFound("bookingId.equals=" + (bookingId + 1));
    }

    private void defaultClinicMessageFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultClinicMessageShouldBeFound(shouldBeFound);
        defaultClinicMessageShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultClinicMessageShouldBeFound(String filter) throws Exception {
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL.toString())))
            .andExpect(jsonPath("$.[*].purpose").value(hasItem(DEFAULT_PURPOSE)))
            .andExpect(jsonPath("$.[*].toPhone").value(hasItem(DEFAULT_TO_PHONE)))
            .andExpect(jsonPath("$.[*].templateKey").value(hasItem(DEFAULT_TEMPLATE_KEY)))
            .andExpect(jsonPath("$.[*].paramsJson").value(hasItem(DEFAULT_PARAMS_JSON)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].cost").value(hasItem(sameNumber(DEFAULT_COST))));

        // Check, that the count call also returns 1
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultClinicMessageShouldNotBeFound(String filter) throws Exception {
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restClinicMessageMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingClinicMessage() throws Exception {
        // Get the clinicMessage
        restClinicMessageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingClinicMessage() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        clinicMessageSearchRepository.save(clinicMessage);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());

        // Update the clinicMessage
        ClinicMessage updatedClinicMessage = clinicMessageRepository.findById(clinicMessage.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedClinicMessage are not directly saved in db
        em.detach(updatedClinicMessage);
        updatedClinicMessage
            .channel(UPDATED_CHANNEL)
            .purpose(UPDATED_PURPOSE)
            .toPhone(UPDATED_TO_PHONE)
            .templateKey(UPDATED_TEMPLATE_KEY)
            .paramsJson(UPDATED_PARAMS_JSON)
            .status(UPDATED_STATUS)
            .cost(UPDATED_COST);
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(updatedClinicMessage);

        restClinicMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMessageDTO))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedClinicMessageToMatchAllProperties(updatedClinicMessage);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<ClinicMessage> clinicMessageSearchList = Streamable.of(clinicMessageSearchRepository.findAll()).toList();
                ClinicMessage testClinicMessageSearch = clinicMessageSearchList.get(searchDatabaseSizeAfter - 1);

                assertClinicMessageAllPropertiesEquals(testClinicMessageSearch, updatedClinicMessage);
            });
    }

    @Test
    @Transactional
    void putNonExistingClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, clinicMessageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(clinicMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateClinicMessageWithPatch() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicMessage using partial update
        ClinicMessage partialUpdatedClinicMessage = new ClinicMessage();
        partialUpdatedClinicMessage.setId(clinicMessage.getId());

        partialUpdatedClinicMessage.purpose(UPDATED_PURPOSE).paramsJson(UPDATED_PARAMS_JSON).status(UPDATED_STATUS).cost(UPDATED_COST);

        restClinicMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicMessage))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMessage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicMessageUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedClinicMessage, clinicMessage),
            getPersistedClinicMessage(clinicMessage)
        );
    }

    @Test
    @Transactional
    void fullUpdateClinicMessageWithPatch() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the clinicMessage using partial update
        ClinicMessage partialUpdatedClinicMessage = new ClinicMessage();
        partialUpdatedClinicMessage.setId(clinicMessage.getId());

        partialUpdatedClinicMessage
            .channel(UPDATED_CHANNEL)
            .purpose(UPDATED_PURPOSE)
            .toPhone(UPDATED_TO_PHONE)
            .templateKey(UPDATED_TEMPLATE_KEY)
            .paramsJson(UPDATED_PARAMS_JSON)
            .status(UPDATED_STATUS)
            .cost(UPDATED_COST);

        restClinicMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedClinicMessage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedClinicMessage))
            )
            .andExpect(status().isOk());

        // Validate the ClinicMessage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertClinicMessageUpdatableFieldsEquals(partialUpdatedClinicMessage, getPersistedClinicMessage(partialUpdatedClinicMessage));
    }

    @Test
    @Transactional
    void patchNonExistingClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, clinicMessageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(clinicMessageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamClinicMessage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        clinicMessage.setId(longCount.incrementAndGet());

        // Create the ClinicMessage
        ClinicMessageDTO clinicMessageDTO = clinicMessageMapper.toDto(clinicMessage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restClinicMessageMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(clinicMessageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ClinicMessage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteClinicMessage() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);
        clinicMessageRepository.save(clinicMessage);
        clinicMessageSearchRepository.save(clinicMessage);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the clinicMessage
        restClinicMessageMockMvc
            .perform(delete(ENTITY_API_URL_ID, clinicMessage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(clinicMessageSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchClinicMessage() throws Exception {
        // Initialize the database
        insertedClinicMessage = clinicMessageRepository.saveAndFlush(clinicMessage);
        clinicMessageSearchRepository.save(clinicMessage);

        // Search the clinicMessage
        restClinicMessageMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + clinicMessage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(clinicMessage.getId().intValue())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL.toString())))
            .andExpect(jsonPath("$.[*].purpose").value(hasItem(DEFAULT_PURPOSE)))
            .andExpect(jsonPath("$.[*].toPhone").value(hasItem(DEFAULT_TO_PHONE)))
            .andExpect(jsonPath("$.[*].templateKey").value(hasItem(DEFAULT_TEMPLATE_KEY)))
            .andExpect(jsonPath("$.[*].paramsJson").value(hasItem(DEFAULT_PARAMS_JSON.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].cost").value(hasItem(sameNumber(DEFAULT_COST))));
    }

    protected long getRepositoryCount() {
        return clinicMessageRepository.count();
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

    protected ClinicMessage getPersistedClinicMessage(ClinicMessage clinicMessage) {
        return clinicMessageRepository.findById(clinicMessage.getId()).orElseThrow();
    }

    protected void assertPersistedClinicMessageToMatchAllProperties(ClinicMessage expectedClinicMessage) {
        assertClinicMessageAllPropertiesEquals(expectedClinicMessage, getPersistedClinicMessage(expectedClinicMessage));
    }

    protected void assertPersistedClinicMessageToMatchUpdatableProperties(ClinicMessage expectedClinicMessage) {
        assertClinicMessageAllUpdatablePropertiesEquals(expectedClinicMessage, getPersistedClinicMessage(expectedClinicMessage));
    }
}

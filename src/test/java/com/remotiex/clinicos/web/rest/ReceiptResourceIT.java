package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.ReceiptAsserts.*;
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
import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.enumeration.ReceiptDelivery;
import com.remotiex.clinicos.repository.ReceiptRepository;
import com.remotiex.clinicos.repository.search.ReceiptSearchRepository;
import com.remotiex.clinicos.service.dto.ReceiptDTO;
import com.remotiex.clinicos.service.mapper.ReceiptMapper;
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
 * Integration tests for the {@link ReceiptResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReceiptResourceIT {

    private static final Long DEFAULT_RECEIPT_NO = 1L;
    private static final Long UPDATED_RECEIPT_NO = 2L;
    private static final Long SMALLER_RECEIPT_NO = 1L - 1L;

    private static final Integer DEFAULT_VERSION = 1;
    private static final Integer UPDATED_VERSION = 2;
    private static final Integer SMALLER_VERSION = 1 - 1;

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(1);
    private static final BigDecimal SMALLER_AMOUNT = new BigDecimal(0 - 1);

    private static final String DEFAULT_LINES_JSON = "AAAAAAAAAA";
    private static final String UPDATED_LINES_JSON = "BBBBBBBBBB";

    private static final String DEFAULT_PUBLIC_TOKEN = "AAAAAAAAAA";
    private static final String UPDATED_PUBLIC_TOKEN = "BBBBBBBBBB";

    private static final ReceiptDelivery DEFAULT_DELIVERY = ReceiptDelivery.SMS;
    private static final ReceiptDelivery UPDATED_DELIVERY = ReceiptDelivery.WHATSAPP_API;

    private static final Instant DEFAULT_DELIVERED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DELIVERED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/receipts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/receipts/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private ReceiptMapper receiptMapper;

    @Autowired
    private ReceiptSearchRepository receiptSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReceiptMockMvc;

    private Receipt receipt;

    private Receipt insertedReceipt;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Receipt createEntity(EntityManager em) {
        Receipt receipt = new Receipt()
            .receiptNo(DEFAULT_RECEIPT_NO)
            .version(DEFAULT_VERSION)
            .amount(DEFAULT_AMOUNT)
            .linesJson(DEFAULT_LINES_JSON)
            .publicToken(DEFAULT_PUBLIC_TOKEN)
            .delivery(DEFAULT_DELIVERY)
            .deliveredAt(DEFAULT_DELIVERED_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        receipt.setClinic(clinic);
        // Add required entity
        Payment payment;
        if (TestUtil.findAll(em, Payment.class).isEmpty()) {
            payment = PaymentResourceIT.createEntity(em);
            em.persist(payment);
            em.flush();
        } else {
            payment = TestUtil.findAll(em, Payment.class).get(0);
        }
        receipt.setPayment(payment);
        return receipt;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Receipt createUpdatedEntity(EntityManager em) {
        Receipt updatedReceipt = new Receipt()
            .receiptNo(UPDATED_RECEIPT_NO)
            .version(UPDATED_VERSION)
            .amount(UPDATED_AMOUNT)
            .linesJson(UPDATED_LINES_JSON)
            .publicToken(UPDATED_PUBLIC_TOKEN)
            .delivery(UPDATED_DELIVERY)
            .deliveredAt(UPDATED_DELIVERED_AT);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedReceipt.setClinic(clinic);
        // Add required entity
        Payment payment;
        if (TestUtil.findAll(em, Payment.class).isEmpty()) {
            payment = PaymentResourceIT.createUpdatedEntity(em);
            em.persist(payment);
            em.flush();
        } else {
            payment = TestUtil.findAll(em, Payment.class).get(0);
        }
        updatedReceipt.setPayment(payment);
        return updatedReceipt;
    }

    @BeforeEach
    void initTest() {
        receipt = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedReceipt != null) {
            receiptRepository.delete(insertedReceipt);
            receiptSearchRepository.delete(insertedReceipt);
            insertedReceipt = null;
        }
    }

    @Test
    @Transactional
    void createReceipt() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);
        var returnedReceiptDTO = om.readValue(
            restReceiptMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReceiptDTO.class
        );

        // Validate the Receipt in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedReceipt = receiptMapper.toEntity(returnedReceiptDTO);
        assertReceiptUpdatableFieldsEquals(returnedReceipt, getPersistedReceipt(returnedReceipt));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedReceipt = returnedReceipt;
    }

    @Test
    @Transactional
    void createReceiptWithExistingId() throws Exception {
        // Create the Receipt with an existing ID
        receipt.setId(1L);
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReceiptNoIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // set the field null
        receipt.setReceiptNo(null);

        // Create the Receipt, which fails.
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkVersionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // set the field null
        receipt.setVersion(null);

        // Create the Receipt, which fails.
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // set the field null
        receipt.setAmount(null);

        // Create the Receipt, which fails.
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPublicTokenIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // set the field null
        receipt.setPublicToken(null);

        // Create the Receipt, which fails.
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDeliveryIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        // set the field null
        receipt.setDelivery(null);

        // Create the Receipt, which fails.
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        restReceiptMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllReceipts() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(receipt.getId().intValue())))
            .andExpect(jsonPath("$.[*].receiptNo").value(hasItem(DEFAULT_RECEIPT_NO.intValue())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].linesJson").value(hasItem(DEFAULT_LINES_JSON)))
            .andExpect(jsonPath("$.[*].publicToken").value(hasItem(DEFAULT_PUBLIC_TOKEN)))
            .andExpect(jsonPath("$.[*].delivery").value(hasItem(DEFAULT_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())));
    }

    @Test
    @Transactional
    void getReceipt() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get the receipt
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL_ID, receipt.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(receipt.getId().intValue()))
            .andExpect(jsonPath("$.receiptNo").value(DEFAULT_RECEIPT_NO.intValue()))
            .andExpect(jsonPath("$.version").value(DEFAULT_VERSION))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.linesJson").value(DEFAULT_LINES_JSON))
            .andExpect(jsonPath("$.publicToken").value(DEFAULT_PUBLIC_TOKEN))
            .andExpect(jsonPath("$.delivery").value(DEFAULT_DELIVERY.toString()))
            .andExpect(jsonPath("$.deliveredAt").value(DEFAULT_DELIVERED_AT.toString()));
    }

    @Test
    @Transactional
    void getReceiptsByIdFiltering() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        Long id = receipt.getId();

        defaultReceiptFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultReceiptFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultReceiptFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo equals to
        defaultReceiptFiltering("receiptNo.equals=" + DEFAULT_RECEIPT_NO, "receiptNo.equals=" + UPDATED_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo in
        defaultReceiptFiltering("receiptNo.in=" + DEFAULT_RECEIPT_NO + "," + UPDATED_RECEIPT_NO, "receiptNo.in=" + UPDATED_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo is not null
        defaultReceiptFiltering("receiptNo.specified=true", "receiptNo.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo is greater than or equal to
        defaultReceiptFiltering("receiptNo.greaterThanOrEqual=" + DEFAULT_RECEIPT_NO, "receiptNo.greaterThanOrEqual=" + UPDATED_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo is less than or equal to
        defaultReceiptFiltering("receiptNo.lessThanOrEqual=" + DEFAULT_RECEIPT_NO, "receiptNo.lessThanOrEqual=" + SMALLER_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo is less than
        defaultReceiptFiltering("receiptNo.lessThan=" + UPDATED_RECEIPT_NO, "receiptNo.lessThan=" + DEFAULT_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByReceiptNoIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where receiptNo is greater than
        defaultReceiptFiltering("receiptNo.greaterThan=" + SMALLER_RECEIPT_NO, "receiptNo.greaterThan=" + DEFAULT_RECEIPT_NO);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version equals to
        defaultReceiptFiltering("version.equals=" + DEFAULT_VERSION, "version.equals=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version in
        defaultReceiptFiltering("version.in=" + DEFAULT_VERSION + "," + UPDATED_VERSION, "version.in=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version is not null
        defaultReceiptFiltering("version.specified=true", "version.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version is greater than or equal to
        defaultReceiptFiltering("version.greaterThanOrEqual=" + DEFAULT_VERSION, "version.greaterThanOrEqual=" + UPDATED_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version is less than or equal to
        defaultReceiptFiltering("version.lessThanOrEqual=" + DEFAULT_VERSION, "version.lessThanOrEqual=" + SMALLER_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version is less than
        defaultReceiptFiltering("version.lessThan=" + UPDATED_VERSION, "version.lessThan=" + DEFAULT_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByVersionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where version is greater than
        defaultReceiptFiltering("version.greaterThan=" + SMALLER_VERSION, "version.greaterThan=" + DEFAULT_VERSION);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount equals to
        defaultReceiptFiltering("amount.equals=" + DEFAULT_AMOUNT, "amount.equals=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount in
        defaultReceiptFiltering("amount.in=" + DEFAULT_AMOUNT + "," + UPDATED_AMOUNT, "amount.in=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount is not null
        defaultReceiptFiltering("amount.specified=true", "amount.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount is greater than or equal to
        defaultReceiptFiltering("amount.greaterThanOrEqual=" + DEFAULT_AMOUNT, "amount.greaterThanOrEqual=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount is less than or equal to
        defaultReceiptFiltering("amount.lessThanOrEqual=" + DEFAULT_AMOUNT, "amount.lessThanOrEqual=" + SMALLER_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount is less than
        defaultReceiptFiltering("amount.lessThan=" + UPDATED_AMOUNT, "amount.lessThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where amount is greater than
        defaultReceiptFiltering("amount.greaterThan=" + SMALLER_AMOUNT, "amount.greaterThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllReceiptsByPublicTokenIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where publicToken equals to
        defaultReceiptFiltering("publicToken.equals=" + DEFAULT_PUBLIC_TOKEN, "publicToken.equals=" + UPDATED_PUBLIC_TOKEN);
    }

    @Test
    @Transactional
    void getAllReceiptsByPublicTokenIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where publicToken in
        defaultReceiptFiltering(
            "publicToken.in=" + DEFAULT_PUBLIC_TOKEN + "," + UPDATED_PUBLIC_TOKEN,
            "publicToken.in=" + UPDATED_PUBLIC_TOKEN
        );
    }

    @Test
    @Transactional
    void getAllReceiptsByPublicTokenIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where publicToken is not null
        defaultReceiptFiltering("publicToken.specified=true", "publicToken.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByPublicTokenContainsSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where publicToken contains
        defaultReceiptFiltering("publicToken.contains=" + DEFAULT_PUBLIC_TOKEN, "publicToken.contains=" + UPDATED_PUBLIC_TOKEN);
    }

    @Test
    @Transactional
    void getAllReceiptsByPublicTokenNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where publicToken does not contain
        defaultReceiptFiltering("publicToken.doesNotContain=" + UPDATED_PUBLIC_TOKEN, "publicToken.doesNotContain=" + DEFAULT_PUBLIC_TOKEN);
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveryIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where delivery equals to
        defaultReceiptFiltering("delivery.equals=" + DEFAULT_DELIVERY, "delivery.equals=" + UPDATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveryIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where delivery in
        defaultReceiptFiltering("delivery.in=" + DEFAULT_DELIVERY + "," + UPDATED_DELIVERY, "delivery.in=" + UPDATED_DELIVERY);
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveryIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where delivery is not null
        defaultReceiptFiltering("delivery.specified=true", "delivery.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveredAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where deliveredAt equals to
        defaultReceiptFiltering("deliveredAt.equals=" + DEFAULT_DELIVERED_AT, "deliveredAt.equals=" + UPDATED_DELIVERED_AT);
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveredAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where deliveredAt in
        defaultReceiptFiltering(
            "deliveredAt.in=" + DEFAULT_DELIVERED_AT + "," + UPDATED_DELIVERED_AT,
            "deliveredAt.in=" + UPDATED_DELIVERED_AT
        );
    }

    @Test
    @Transactional
    void getAllReceiptsByDeliveredAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        // Get all the receiptList where deliveredAt is not null
        defaultReceiptFiltering("deliveredAt.specified=true", "deliveredAt.specified=false");
    }

    @Test
    @Transactional
    void getAllReceiptsByClinicIsEqualToSomething() throws Exception {
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            receiptRepository.saveAndFlush(receipt);
            clinic = ClinicResourceIT.createEntity();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        em.persist(clinic);
        em.flush();
        receipt.setClinic(clinic);
        receiptRepository.saveAndFlush(receipt);
        Long clinicId = clinic.getId();
        // Get all the receiptList where clinic equals to clinicId
        defaultReceiptShouldBeFound("clinicId.equals=" + clinicId);

        // Get all the receiptList where clinic equals to (clinicId + 1)
        defaultReceiptShouldNotBeFound("clinicId.equals=" + (clinicId + 1));
    }

    @Test
    @Transactional
    void getAllReceiptsByPaymentIsEqualToSomething() throws Exception {
        Payment payment;
        if (TestUtil.findAll(em, Payment.class).isEmpty()) {
            receiptRepository.saveAndFlush(receipt);
            payment = PaymentResourceIT.createEntity(em);
        } else {
            payment = TestUtil.findAll(em, Payment.class).get(0);
        }
        em.persist(payment);
        em.flush();
        receipt.setPayment(payment);
        receiptRepository.saveAndFlush(receipt);
        Long paymentId = payment.getId();
        // Get all the receiptList where payment equals to paymentId
        defaultReceiptShouldBeFound("paymentId.equals=" + paymentId);

        // Get all the receiptList where payment equals to (paymentId + 1)
        defaultReceiptShouldNotBeFound("paymentId.equals=" + (paymentId + 1));
    }

    @Test
    @Transactional
    void getAllReceiptsBySupersedesReceiptIsEqualToSomething() throws Exception {
        Receipt supersedesReceipt;
        if (TestUtil.findAll(em, Receipt.class).isEmpty()) {
            receiptRepository.saveAndFlush(receipt);
            supersedesReceipt = ReceiptResourceIT.createEntity(em);
        } else {
            supersedesReceipt = TestUtil.findAll(em, Receipt.class).get(0);
        }
        em.persist(supersedesReceipt);
        em.flush();
        receipt.setSupersedesReceipt(supersedesReceipt);
        receiptRepository.saveAndFlush(receipt);
        Long supersedesReceiptId = supersedesReceipt.getId();
        // Get all the receiptList where supersedesReceipt equals to supersedesReceiptId
        defaultReceiptShouldBeFound("supersedesReceiptId.equals=" + supersedesReceiptId);

        // Get all the receiptList where supersedesReceipt equals to (supersedesReceiptId + 1)
        defaultReceiptShouldNotBeFound("supersedesReceiptId.equals=" + (supersedesReceiptId + 1));
    }

    @Test
    @Transactional
    void getAllReceiptsByMessageIsEqualToSomething() throws Exception {
        ClinicMessage message;
        if (TestUtil.findAll(em, ClinicMessage.class).isEmpty()) {
            receiptRepository.saveAndFlush(receipt);
            message = ClinicMessageResourceIT.createEntity(em);
        } else {
            message = TestUtil.findAll(em, ClinicMessage.class).get(0);
        }
        em.persist(message);
        em.flush();
        receipt.setMessage(message);
        receiptRepository.saveAndFlush(receipt);
        Long messageId = message.getId();
        // Get all the receiptList where message equals to messageId
        defaultReceiptShouldBeFound("messageId.equals=" + messageId);

        // Get all the receiptList where message equals to (messageId + 1)
        defaultReceiptShouldNotBeFound("messageId.equals=" + (messageId + 1));
    }

    private void defaultReceiptFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultReceiptShouldBeFound(shouldBeFound);
        defaultReceiptShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultReceiptShouldBeFound(String filter) throws Exception {
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(receipt.getId().intValue())))
            .andExpect(jsonPath("$.[*].receiptNo").value(hasItem(DEFAULT_RECEIPT_NO.intValue())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].linesJson").value(hasItem(DEFAULT_LINES_JSON)))
            .andExpect(jsonPath("$.[*].publicToken").value(hasItem(DEFAULT_PUBLIC_TOKEN)))
            .andExpect(jsonPath("$.[*].delivery").value(hasItem(DEFAULT_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())));

        // Check, that the count call also returns 1
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultReceiptShouldNotBeFound(String filter) throws Exception {
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restReceiptMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingReceipt() throws Exception {
        // Get the receipt
        restReceiptMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReceipt() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        receiptSearchRepository.save(receipt);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());

        // Update the receipt
        Receipt updatedReceipt = receiptRepository.findById(receipt.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReceipt are not directly saved in db
        em.detach(updatedReceipt);
        updatedReceipt
            .receiptNo(UPDATED_RECEIPT_NO)
            .version(UPDATED_VERSION)
            .amount(UPDATED_AMOUNT)
            .linesJson(UPDATED_LINES_JSON)
            .publicToken(UPDATED_PUBLIC_TOKEN)
            .delivery(UPDATED_DELIVERY)
            .deliveredAt(UPDATED_DELIVERED_AT);
        ReceiptDTO receiptDTO = receiptMapper.toDto(updatedReceipt);

        restReceiptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, receiptDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO))
            )
            .andExpect(status().isOk());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReceiptToMatchAllProperties(updatedReceipt);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Receipt> receiptSearchList = Streamable.of(receiptSearchRepository.findAll()).toList();
                Receipt testReceiptSearch = receiptSearchList.get(searchDatabaseSizeAfter - 1);

                assertReceiptAllPropertiesEquals(testReceiptSearch, updatedReceipt);
            });
    }

    @Test
    @Transactional
    void putNonExistingReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, receiptDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(receiptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateReceiptWithPatch() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the receipt using partial update
        Receipt partialUpdatedReceipt = new Receipt();
        partialUpdatedReceipt.setId(receipt.getId());

        partialUpdatedReceipt.receiptNo(UPDATED_RECEIPT_NO).linesJson(UPDATED_LINES_JSON).publicToken(UPDATED_PUBLIC_TOKEN);

        restReceiptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReceipt.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReceipt))
            )
            .andExpect(status().isOk());

        // Validate the Receipt in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReceiptUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedReceipt, receipt), getPersistedReceipt(receipt));
    }

    @Test
    @Transactional
    void fullUpdateReceiptWithPatch() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the receipt using partial update
        Receipt partialUpdatedReceipt = new Receipt();
        partialUpdatedReceipt.setId(receipt.getId());

        partialUpdatedReceipt
            .receiptNo(UPDATED_RECEIPT_NO)
            .version(UPDATED_VERSION)
            .amount(UPDATED_AMOUNT)
            .linesJson(UPDATED_LINES_JSON)
            .publicToken(UPDATED_PUBLIC_TOKEN)
            .delivery(UPDATED_DELIVERY)
            .deliveredAt(UPDATED_DELIVERED_AT);

        restReceiptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReceipt.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReceipt))
            )
            .andExpect(status().isOk());

        // Validate the Receipt in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReceiptUpdatableFieldsEquals(partialUpdatedReceipt, getPersistedReceipt(partialUpdatedReceipt));
    }

    @Test
    @Transactional
    void patchNonExistingReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, receiptDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(receiptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(receiptDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReceipt() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        receipt.setId(longCount.incrementAndGet());

        // Create the Receipt
        ReceiptDTO receiptDTO = receiptMapper.toDto(receipt);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReceiptMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(receiptDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Receipt in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteReceipt() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);
        receiptRepository.save(receipt);
        receiptSearchRepository.save(receipt);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the receipt
        restReceiptMockMvc
            .perform(delete(ENTITY_API_URL_ID, receipt.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(receiptSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchReceipt() throws Exception {
        // Initialize the database
        insertedReceipt = receiptRepository.saveAndFlush(receipt);
        receiptSearchRepository.save(receipt);

        // Search the receipt
        restReceiptMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + receipt.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(receipt.getId().intValue())))
            .andExpect(jsonPath("$.[*].receiptNo").value(hasItem(DEFAULT_RECEIPT_NO.intValue())))
            .andExpect(jsonPath("$.[*].version").value(hasItem(DEFAULT_VERSION)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].linesJson").value(hasItem(DEFAULT_LINES_JSON.toString())))
            .andExpect(jsonPath("$.[*].publicToken").value(hasItem(DEFAULT_PUBLIC_TOKEN)))
            .andExpect(jsonPath("$.[*].delivery").value(hasItem(DEFAULT_DELIVERY.toString())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())));
    }

    protected long getRepositoryCount() {
        return receiptRepository.count();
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

    protected Receipt getPersistedReceipt(Receipt receipt) {
        return receiptRepository.findById(receipt.getId()).orElseThrow();
    }

    protected void assertPersistedReceiptToMatchAllProperties(Receipt expectedReceipt) {
        assertReceiptAllPropertiesEquals(expectedReceipt, getPersistedReceipt(expectedReceipt));
    }

    protected void assertPersistedReceiptToMatchUpdatableProperties(Receipt expectedReceipt) {
        assertReceiptAllUpdatablePropertiesEquals(expectedReceipt, getPersistedReceipt(expectedReceipt));
    }
}

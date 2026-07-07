package com.remotiex.clinicos.web.rest;

import static com.remotiex.clinicos.domain.PaymentComplaintAsserts.*;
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
import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import com.remotiex.clinicos.repository.PaymentComplaintRepository;
import com.remotiex.clinicos.repository.search.PaymentComplaintSearchRepository;
import com.remotiex.clinicos.service.dto.PaymentComplaintDTO;
import com.remotiex.clinicos.service.mapper.PaymentComplaintMapper;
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
 * Integration tests for the {@link PaymentComplaintResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PaymentComplaintResourceIT {

    private static final BigDecimal DEFAULT_CLAIMED_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_CLAIMED_AMOUNT = new BigDecimal(1);

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final ComplaintStatus DEFAULT_STATUS = ComplaintStatus.OPEN;
    private static final ComplaintStatus UPDATED_STATUS = ComplaintStatus.RESOLVED_ADJUSTED;

    private static final String ENTITY_API_URL = "/api/payment-complaints";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/payment-complaints/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PaymentComplaintRepository paymentComplaintRepository;

    @Autowired
    private PaymentComplaintMapper paymentComplaintMapper;

    @Autowired
    private PaymentComplaintSearchRepository paymentComplaintSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPaymentComplaintMockMvc;

    private PaymentComplaint paymentComplaint;

    private PaymentComplaint insertedPaymentComplaint;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentComplaint createEntity(EntityManager em) {
        PaymentComplaint paymentComplaint = new PaymentComplaint()
            .claimedAmount(DEFAULT_CLAIMED_AMOUNT)
            .note(DEFAULT_NOTE)
            .status(DEFAULT_STATUS);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        paymentComplaint.setClinic(clinic);
        // Add required entity
        Receipt receipt;
        if (TestUtil.findAll(em, Receipt.class).isEmpty()) {
            receipt = ReceiptResourceIT.createEntity(em);
            em.persist(receipt);
            em.flush();
        } else {
            receipt = TestUtil.findAll(em, Receipt.class).get(0);
        }
        paymentComplaint.setReceipt(receipt);
        return paymentComplaint;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PaymentComplaint createUpdatedEntity(EntityManager em) {
        PaymentComplaint updatedPaymentComplaint = new PaymentComplaint()
            .claimedAmount(UPDATED_CLAIMED_AMOUNT)
            .note(UPDATED_NOTE)
            .status(UPDATED_STATUS);
        // Add required entity
        Clinic clinic;
        if (TestUtil.findAll(em, Clinic.class).isEmpty()) {
            clinic = ClinicResourceIT.createUpdatedEntity();
            em.persist(clinic);
            em.flush();
        } else {
            clinic = TestUtil.findAll(em, Clinic.class).get(0);
        }
        updatedPaymentComplaint.setClinic(clinic);
        // Add required entity
        Receipt receipt;
        if (TestUtil.findAll(em, Receipt.class).isEmpty()) {
            receipt = ReceiptResourceIT.createUpdatedEntity(em);
            em.persist(receipt);
            em.flush();
        } else {
            receipt = TestUtil.findAll(em, Receipt.class).get(0);
        }
        updatedPaymentComplaint.setReceipt(receipt);
        return updatedPaymentComplaint;
    }

    @BeforeEach
    void initTest() {
        paymentComplaint = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPaymentComplaint != null) {
            paymentComplaintRepository.delete(insertedPaymentComplaint);
            paymentComplaintSearchRepository.delete(insertedPaymentComplaint);
            insertedPaymentComplaint = null;
        }
    }

    @Test
    @Transactional
    void createPaymentComplaint() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);
        var returnedPaymentComplaintDTO = om.readValue(
            restPaymentComplaintMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(paymentComplaintDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PaymentComplaintDTO.class
        );

        // Validate the PaymentComplaint in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPaymentComplaint = paymentComplaintMapper.toEntity(returnedPaymentComplaintDTO);
        assertPaymentComplaintUpdatableFieldsEquals(returnedPaymentComplaint, getPersistedPaymentComplaint(returnedPaymentComplaint));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedPaymentComplaint = returnedPaymentComplaint;
    }

    @Test
    @Transactional
    void createPaymentComplaintWithExistingId() throws Exception {
        // Create the PaymentComplaint with an existing ID
        paymentComplaint.setId(1L);
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPaymentComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(paymentComplaintDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkClaimedAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        // set the field null
        paymentComplaint.setClaimedAmount(null);

        // Create the PaymentComplaint, which fails.
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        restPaymentComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(paymentComplaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        // set the field null
        paymentComplaint.setStatus(null);

        // Create the PaymentComplaint, which fails.
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        restPaymentComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(paymentComplaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPaymentComplaints() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);

        // Get all the paymentComplaintList
        restPaymentComplaintMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentComplaint.getId().intValue())))
            .andExpect(jsonPath("$.[*].claimedAmount").value(hasItem(sameNumber(DEFAULT_CLAIMED_AMOUNT))))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())));
    }

    @Test
    @Transactional
    void getPaymentComplaint() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);

        // Get the paymentComplaint
        restPaymentComplaintMockMvc
            .perform(get(ENTITY_API_URL_ID, paymentComplaint.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(paymentComplaint.getId().intValue()))
            .andExpect(jsonPath("$.claimedAmount").value(sameNumber(DEFAULT_CLAIMED_AMOUNT)))
            .andExpect(jsonPath("$.note").value(DEFAULT_NOTE))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPaymentComplaint() throws Exception {
        // Get the paymentComplaint
        restPaymentComplaintMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPaymentComplaint() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        paymentComplaintSearchRepository.save(paymentComplaint);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());

        // Update the paymentComplaint
        PaymentComplaint updatedPaymentComplaint = paymentComplaintRepository.findById(paymentComplaint.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPaymentComplaint are not directly saved in db
        em.detach(updatedPaymentComplaint);
        updatedPaymentComplaint.claimedAmount(UPDATED_CLAIMED_AMOUNT).note(UPDATED_NOTE).status(UPDATED_STATUS);
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(updatedPaymentComplaint);

        restPaymentComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentComplaintDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(paymentComplaintDTO))
            )
            .andExpect(status().isOk());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPaymentComplaintToMatchAllProperties(updatedPaymentComplaint);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<PaymentComplaint> paymentComplaintSearchList = Streamable.of(paymentComplaintSearchRepository.findAll()).toList();
                PaymentComplaint testPaymentComplaintSearch = paymentComplaintSearchList.get(searchDatabaseSizeAfter - 1);

                assertPaymentComplaintAllPropertiesEquals(testPaymentComplaintSearch, updatedPaymentComplaint);
            });
    }

    @Test
    @Transactional
    void putNonExistingPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, paymentComplaintDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(paymentComplaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(paymentComplaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(paymentComplaintDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePaymentComplaintWithPatch() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the paymentComplaint using partial update
        PaymentComplaint partialUpdatedPaymentComplaint = new PaymentComplaint();
        partialUpdatedPaymentComplaint.setId(paymentComplaint.getId());

        partialUpdatedPaymentComplaint.note(UPDATED_NOTE);

        restPaymentComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentComplaint.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPaymentComplaint))
            )
            .andExpect(status().isOk());

        // Validate the PaymentComplaint in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPaymentComplaintUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPaymentComplaint, paymentComplaint),
            getPersistedPaymentComplaint(paymentComplaint)
        );
    }

    @Test
    @Transactional
    void fullUpdatePaymentComplaintWithPatch() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the paymentComplaint using partial update
        PaymentComplaint partialUpdatedPaymentComplaint = new PaymentComplaint();
        partialUpdatedPaymentComplaint.setId(paymentComplaint.getId());

        partialUpdatedPaymentComplaint.claimedAmount(UPDATED_CLAIMED_AMOUNT).note(UPDATED_NOTE).status(UPDATED_STATUS);

        restPaymentComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPaymentComplaint.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPaymentComplaint))
            )
            .andExpect(status().isOk());

        // Validate the PaymentComplaint in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPaymentComplaintUpdatableFieldsEquals(
            partialUpdatedPaymentComplaint,
            getPersistedPaymentComplaint(partialUpdatedPaymentComplaint)
        );
    }

    @Test
    @Transactional
    void patchNonExistingPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, paymentComplaintDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(paymentComplaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(paymentComplaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPaymentComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        paymentComplaint.setId(longCount.incrementAndGet());

        // Create the PaymentComplaint
        PaymentComplaintDTO paymentComplaintDTO = paymentComplaintMapper.toDto(paymentComplaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPaymentComplaintMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(paymentComplaintDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PaymentComplaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePaymentComplaint() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);
        paymentComplaintRepository.save(paymentComplaint);
        paymentComplaintSearchRepository.save(paymentComplaint);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the paymentComplaint
        restPaymentComplaintMockMvc
            .perform(delete(ENTITY_API_URL_ID, paymentComplaint.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(paymentComplaintSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPaymentComplaint() throws Exception {
        // Initialize the database
        insertedPaymentComplaint = paymentComplaintRepository.saveAndFlush(paymentComplaint);
        paymentComplaintSearchRepository.save(paymentComplaint);

        // Search the paymentComplaint
        restPaymentComplaintMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + paymentComplaint.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(paymentComplaint.getId().intValue())))
            .andExpect(jsonPath("$.[*].claimedAmount").value(hasItem(sameNumber(DEFAULT_CLAIMED_AMOUNT))))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())));
    }

    protected long getRepositoryCount() {
        return paymentComplaintRepository.count();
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

    protected PaymentComplaint getPersistedPaymentComplaint(PaymentComplaint paymentComplaint) {
        return paymentComplaintRepository.findById(paymentComplaint.getId()).orElseThrow();
    }

    protected void assertPersistedPaymentComplaintToMatchAllProperties(PaymentComplaint expectedPaymentComplaint) {
        assertPaymentComplaintAllPropertiesEquals(expectedPaymentComplaint, getPersistedPaymentComplaint(expectedPaymentComplaint));
    }

    protected void assertPersistedPaymentComplaintToMatchUpdatableProperties(PaymentComplaint expectedPaymentComplaint) {
        assertPaymentComplaintAllUpdatablePropertiesEquals(
            expectedPaymentComplaint,
            getPersistedPaymentComplaint(expectedPaymentComplaint)
        );
    }
}

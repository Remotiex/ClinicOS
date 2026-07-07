package com.remotiex.clinicos.web.rest;

import com.remotiex.clinicos.repository.PaymentComplaintRepository;
import com.remotiex.clinicos.service.PaymentComplaintService;
import com.remotiex.clinicos.service.dto.PaymentComplaintDTO;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.remotiex.clinicos.domain.PaymentComplaint}.
 */
@RestController
@RequestMapping("/api/payment-complaints")
public class PaymentComplaintResource {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentComplaintResource.class);

    private static final String ENTITY_NAME = "paymentComplaint";

    @Value("${jhipster.clientApp.name:clinicos}")
    private String applicationName;

    private final PaymentComplaintService paymentComplaintService;

    private final PaymentComplaintRepository paymentComplaintRepository;

    public PaymentComplaintResource(
        PaymentComplaintService paymentComplaintService,
        PaymentComplaintRepository paymentComplaintRepository
    ) {
        this.paymentComplaintService = paymentComplaintService;
        this.paymentComplaintRepository = paymentComplaintRepository;
    }

    /**
     * {@code POST  /payment-complaints} : Create a new paymentComplaint.
     *
     * @param paymentComplaintDTO the paymentComplaintDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new paymentComplaintDTO, or with status {@code 400 (Bad Request)} if the paymentComplaint has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PaymentComplaintDTO> createPaymentComplaint(@Valid @RequestBody PaymentComplaintDTO paymentComplaintDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save PaymentComplaint : {}", paymentComplaintDTO);
        if (paymentComplaintDTO.getId() != null) {
            throw new BadRequestAlertException("A new paymentComplaint cannot already have an ID", ENTITY_NAME, "idexists");
        }
        paymentComplaintDTO = paymentComplaintService.save(paymentComplaintDTO);
        return ResponseEntity.created(new URI("/api/payment-complaints/" + paymentComplaintDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, paymentComplaintDTO.getId().toString()))
            .body(paymentComplaintDTO);
    }

    /**
     * {@code PUT  /payment-complaints/:id} : Updates an existing paymentComplaint.
     *
     * @param id the id of the paymentComplaintDTO to save.
     * @param paymentComplaintDTO the paymentComplaintDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paymentComplaintDTO,
     * or with status {@code 400 (Bad Request)} if the paymentComplaintDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the paymentComplaintDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PaymentComplaintDTO> updatePaymentComplaint(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PaymentComplaintDTO paymentComplaintDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PaymentComplaint : {}, {}", id, paymentComplaintDTO);
        if (paymentComplaintDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paymentComplaintDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paymentComplaintRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        paymentComplaintDTO = paymentComplaintService.update(paymentComplaintDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paymentComplaintDTO.getId().toString()))
            .body(paymentComplaintDTO);
    }

    /**
     * {@code PATCH  /payment-complaints/:id} : Partial updates given fields of an existing paymentComplaint, field will ignore if it is null
     *
     * @param id the id of the paymentComplaintDTO to save.
     * @param paymentComplaintDTO the paymentComplaintDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paymentComplaintDTO,
     * or with status {@code 400 (Bad Request)} if the paymentComplaintDTO is not valid,
     * or with status {@code 404 (Not Found)} if the paymentComplaintDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the paymentComplaintDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PaymentComplaintDTO> partialUpdatePaymentComplaint(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PaymentComplaintDTO paymentComplaintDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PaymentComplaint partially : {}, {}", id, paymentComplaintDTO);
        if (paymentComplaintDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paymentComplaintDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paymentComplaintRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PaymentComplaintDTO> result = paymentComplaintService.partialUpdate(paymentComplaintDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paymentComplaintDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /payment-complaints} : get all the Payment Complaints.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Payment Complaints in body.
     */
    @GetMapping("")
    public List<PaymentComplaintDTO> getAllPaymentComplaints() {
        LOG.debug("REST request to get all PaymentComplaints");
        return paymentComplaintService.findAll();
    }

    /**
     * {@code GET  /payment-complaints/:id} : get the "id" paymentComplaint.
     *
     * @param id the id of the paymentComplaintDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the paymentComplaintDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentComplaintDTO> getPaymentComplaint(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PaymentComplaint : {}", id);
        Optional<PaymentComplaintDTO> paymentComplaintDTO = paymentComplaintService.findOne(id);
        return ResponseUtil.wrapOrNotFound(paymentComplaintDTO);
    }

    /**
     * {@code DELETE  /payment-complaints/:id} : delete the "id" paymentComplaint.
     *
     * @param id the id of the paymentComplaintDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentComplaint(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PaymentComplaint : {}", id);
        paymentComplaintService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /payment-complaints/_search?query=:query} : search for the paymentComplaint corresponding
     * to the query.
     *
     * @param query the query of the paymentComplaint search.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public List<PaymentComplaintDTO> searchPaymentComplaints(@RequestParam("query") String query) {
        LOG.debug("REST request to search PaymentComplaints for query {}", query);
        try {
            return paymentComplaintService.search(query);
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}

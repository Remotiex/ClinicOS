package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.repository.PaymentComplaintRepository;
import com.remotiex.clinicos.repository.search.PaymentComplaintSearchRepository;
import com.remotiex.clinicos.service.dto.PaymentComplaintDTO;
import com.remotiex.clinicos.service.mapper.PaymentComplaintMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.PaymentComplaint}.
 */
@Service
@Transactional
public class PaymentComplaintService {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentComplaintService.class);

    private final PaymentComplaintRepository paymentComplaintRepository;

    private final PaymentComplaintMapper paymentComplaintMapper;

    private final PaymentComplaintSearchRepository paymentComplaintSearchRepository;

    public PaymentComplaintService(
        PaymentComplaintRepository paymentComplaintRepository,
        PaymentComplaintMapper paymentComplaintMapper,
        PaymentComplaintSearchRepository paymentComplaintSearchRepository
    ) {
        this.paymentComplaintRepository = paymentComplaintRepository;
        this.paymentComplaintMapper = paymentComplaintMapper;
        this.paymentComplaintSearchRepository = paymentComplaintSearchRepository;
    }

    /**
     * Save a paymentComplaint.
     *
     * @param paymentComplaintDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentComplaintDTO save(PaymentComplaintDTO paymentComplaintDTO) {
        LOG.debug("Request to save PaymentComplaint : {}", paymentComplaintDTO);
        PaymentComplaint paymentComplaint = paymentComplaintMapper.toEntity(paymentComplaintDTO);
        paymentComplaint = paymentComplaintRepository.save(paymentComplaint);
        paymentComplaintSearchRepository.index(paymentComplaint);
        return paymentComplaintMapper.toDto(paymentComplaint);
    }

    /**
     * Update a paymentComplaint.
     *
     * @param paymentComplaintDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentComplaintDTO update(PaymentComplaintDTO paymentComplaintDTO) {
        LOG.debug("Request to update PaymentComplaint : {}", paymentComplaintDTO);
        PaymentComplaint paymentComplaint = paymentComplaintMapper.toEntity(paymentComplaintDTO);
        paymentComplaint = paymentComplaintRepository.save(paymentComplaint);
        paymentComplaintSearchRepository.index(paymentComplaint);
        return paymentComplaintMapper.toDto(paymentComplaint);
    }

    /**
     * Partially update a paymentComplaint.
     *
     * @param paymentComplaintDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PaymentComplaintDTO> partialUpdate(PaymentComplaintDTO paymentComplaintDTO) {
        LOG.debug("Request to partially update PaymentComplaint : {}", paymentComplaintDTO);

        return paymentComplaintRepository
            .findById(paymentComplaintDTO.getId())
            .map(existingPaymentComplaint -> {
                paymentComplaintMapper.partialUpdate(existingPaymentComplaint, paymentComplaintDTO);

                return existingPaymentComplaint;
            })
            .map(paymentComplaintRepository::save)
            .map(savedPaymentComplaint -> {
                paymentComplaintSearchRepository.index(savedPaymentComplaint);
                return savedPaymentComplaint;
            })
            .map(paymentComplaintMapper::toDto);
    }

    /**
     * Get all the paymentComplaints.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PaymentComplaintDTO> findAll() {
        LOG.debug("Request to get all PaymentComplaints");
        return paymentComplaintRepository
            .findAll()
            .stream()
            .map(paymentComplaintMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one paymentComplaint by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PaymentComplaintDTO> findOne(Long id) {
        LOG.debug("Request to get PaymentComplaint : {}", id);
        return paymentComplaintRepository.findById(id).map(paymentComplaintMapper::toDto);
    }

    /**
     * Delete the paymentComplaint by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PaymentComplaint : {}", id);
        paymentComplaintRepository.deleteById(id);
        paymentComplaintSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the paymentComplaint corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PaymentComplaintDTO> search(String query) {
        LOG.debug("Request to search PaymentComplaints for query {}", query);
        try {
            return StreamSupport.stream(paymentComplaintSearchRepository.search(query).spliterator(), false)
                .map(paymentComplaintMapper::toDto)
                .toList();
        } catch (RuntimeException e) {
            throw e;
        }
    }
}

package com.remotiex.clinicos.service;

import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.repository.ReceiptRepository;
import com.remotiex.clinicos.repository.search.ReceiptSearchRepository;
import com.remotiex.clinicos.service.dto.ReceiptDTO;
import com.remotiex.clinicos.service.mapper.ReceiptMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.remotiex.clinicos.domain.Receipt}.
 */
@Service
@Transactional
public class ReceiptService {

    private static final Logger LOG = LoggerFactory.getLogger(ReceiptService.class);

    private final ReceiptRepository receiptRepository;

    private final ReceiptMapper receiptMapper;

    private final ReceiptSearchRepository receiptSearchRepository;

    public ReceiptService(
        ReceiptRepository receiptRepository,
        ReceiptMapper receiptMapper,
        ReceiptSearchRepository receiptSearchRepository
    ) {
        this.receiptRepository = receiptRepository;
        this.receiptMapper = receiptMapper;
        this.receiptSearchRepository = receiptSearchRepository;
    }

    /**
     * Save a receipt.
     *
     * @param receiptDTO the entity to save.
     * @return the persisted entity.
     */
    public ReceiptDTO save(ReceiptDTO receiptDTO) {
        LOG.debug("Request to save Receipt : {}", receiptDTO);
        Receipt receipt = receiptMapper.toEntity(receiptDTO);
        receipt = receiptRepository.save(receipt);
        receiptSearchRepository.index(receipt);
        return receiptMapper.toDto(receipt);
    }

    /**
     * Update a receipt.
     *
     * @param receiptDTO the entity to save.
     * @return the persisted entity.
     */
    public ReceiptDTO update(ReceiptDTO receiptDTO) {
        LOG.debug("Request to update Receipt : {}", receiptDTO);
        Receipt receipt = receiptMapper.toEntity(receiptDTO);
        receipt = receiptRepository.save(receipt);
        receiptSearchRepository.index(receipt);
        return receiptMapper.toDto(receipt);
    }

    /**
     * Partially update a receipt.
     *
     * @param receiptDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ReceiptDTO> partialUpdate(ReceiptDTO receiptDTO) {
        LOG.debug("Request to partially update Receipt : {}", receiptDTO);

        return receiptRepository
            .findById(receiptDTO.getId())
            .map(existingReceipt -> {
                receiptMapper.partialUpdate(existingReceipt, receiptDTO);

                return existingReceipt;
            })
            .map(receiptRepository::save)
            .map(savedReceipt -> {
                receiptSearchRepository.index(savedReceipt);
                return savedReceipt;
            })
            .map(receiptMapper::toDto);
    }

    /**
     * Get one receipt by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ReceiptDTO> findOne(Long id) {
        LOG.debug("Request to get Receipt : {}", id);
        return receiptRepository.findById(id).map(receiptMapper::toDto);
    }

    /**
     * Delete the receipt by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Receipt : {}", id);
        receiptRepository.deleteById(id);
        receiptSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the receipt corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReceiptDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Receipts for query {}", query);
        return receiptSearchRepository.search(query, pageable).map(receiptMapper::toDto);
    }
}

package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Receipt;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReceiptRepositoryEx extends JpaRepository<Receipt, Long> {
    /** The patient's unguessable receipt URL — public, no auth. */
    @EntityGraph(attributePaths = { "payment", "clinic" })
    Optional<Receipt> findOneByPublicToken(String publicToken);

    /** Next number in this clinic's receipt sequence. */
    Optional<Receipt> findFirstByClinic_IdOrderByReceiptNoDesc(Long clinicId);

    /** The current (latest) version of the receipt for a payment. */
    Optional<Receipt> findFirstByPayment_IdOrderByVersionDesc(Long paymentId);

    Optional<Receipt> findOneByIdAndClinic_Id(Long id, Long clinicId);
}

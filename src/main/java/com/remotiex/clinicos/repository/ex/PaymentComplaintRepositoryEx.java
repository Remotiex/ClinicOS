package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** FR-58: complaints are visible to the OWNER only — never to the receptionist being audited. */
@Repository
public interface PaymentComplaintRepositoryEx extends JpaRepository<PaymentComplaint, Long> {
    @EntityGraph(attributePaths = { "receipt" })
    List<PaymentComplaint> findByClinic_IdOrderByIdDesc(Long clinicId);

    @EntityGraph(attributePaths = { "receipt" })
    List<PaymentComplaint> findByClinic_IdAndStatusOrderByIdDesc(Long clinicId, ComplaintStatus status);

    @EntityGraph(attributePaths = { "receipt" })
    Optional<PaymentComplaint> findOneByIdAndClinic_Id(Long id, Long clinicId);
}

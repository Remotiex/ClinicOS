package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /** Owner dashboard (F1) — pending complaints need action NOW, regardless of when they were filed. */
    long countByClinic_IdAndStatus(Long clinicId, ComplaintStatus status);

    /**
     * Owner dashboard (F1: FR-58) — "complaint counts per receptionist." {@code Payment.verifiedBy} is
     * the desk member who recorded the payment (set in {@code PaymentServiceEx.record}) — the audited
     * party. {@code PaymentComplaint} carries no timestamp of its own, so this is anchored to the
     * underlying visit's date, same as every other metric in the dashboard.
     */
    @Query(
        "select p.verifiedBy.id as userProfileId, p.verifiedBy.fullName as fullName, count(c) as total " +
            "from PaymentComplaint c join c.receipt r join r.payment p " +
            "where c.clinic.id = :clinicId and p.booking.shiftInstance.date between :from and :to " +
            "group by p.verifiedBy.id, p.verifiedBy.fullName"
    )
    List<ReceptionistComplaintCount> complaintCountsByReceptionist(
        @Param("clinicId") Long clinicId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    interface ReceptionistComplaintCount {
        Long getUserProfileId();
        String getFullName();
        long getTotal();
    }
}

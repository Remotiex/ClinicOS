package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.domain.enumeration.ComplaintStatus;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import com.remotiex.clinicos.repository.ex.PaymentComplaintRepositoryEx;
import com.remotiex.clinicos.repository.ex.ReceiptRepositoryEx;
import com.remotiex.clinicos.repository.search.PaymentComplaintSearchRepository;
import com.remotiex.clinicos.service.ex.dto.ComplaintDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.OpenComplaintVM;
import com.remotiex.clinicos.web.rest.ex.vm.ResolveComplaintVM;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * FR-58 mismatch complaints — the other half of the anti-fraud control.
 *
 * <p>The patient opens one from their receipt link (no account, no auth — the token is the credential).
 * It routes <b>directly and only to the OWNER</b>; the receptionist who took the payment can never see
 * it. Resolving by adjustment reverses the posting and re-sends a corrected receipt.
 */
@Service
@Transactional
public class ComplaintServiceEx {

    private final TenantContextEx tenant;
    private final ReceiptRepositoryEx receiptRepositoryEx;
    private final PaymentComplaintRepositoryEx complaintRepositoryEx;
    private final PaymentComplaintSearchRepository complaintSearchRepository;
    private final PaymentServiceEx payments;
    private final AuditLogRecorderEx audit;
    private final AfterCommitExecutorEx afterCommit;

    public ComplaintServiceEx(
        TenantContextEx tenant,
        ReceiptRepositoryEx receiptRepositoryEx,
        PaymentComplaintRepositoryEx complaintRepositoryEx,
        PaymentComplaintSearchRepository complaintSearchRepository,
        PaymentServiceEx payments,
        AuditLogRecorderEx audit,
        AfterCommitExecutorEx afterCommit
    ) {
        this.tenant = tenant;
        this.receiptRepositoryEx = receiptRepositoryEx;
        this.complaintRepositoryEx = complaintRepositoryEx;
        this.complaintSearchRepository = complaintSearchRepository;
        this.payments = payments;
        this.audit = audit;
        this.afterCommit = afterCommit;
    }

    /** PUBLIC — the patient taps "المبلغ غير صحيح" on their receipt. No authentication. */
    public ComplaintDtoEx openFromReceipt(String publicToken, OpenComplaintVM vm) {
        Receipt receipt = receiptRepositoryEx
            .findOneByPublicToken(publicToken)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt not found"));

        PaymentComplaint complaint = new PaymentComplaint()
            .clinic(receipt.getClinic())
            .receipt(receipt)
            .claimedAmount(vm.getClaimedAmount())
            .note(vm.getNote())
            .status(ComplaintStatus.OPEN);
        complaintRepositoryEx.save(complaint);
        afterCommit.run(() -> complaintSearchRepository.index(complaint));
        return toDto(complaint);
    }

    /** OWNER ONLY — invisible to the receptionist being audited. */
    @Transactional(readOnly = true)
    public List<ComplaintDtoEx> list(Long clinicId, ComplaintStatus status) {
        tenant.requireOwner(clinicId);
        List<PaymentComplaint> complaints =
            status != null
                ? complaintRepositoryEx.findByClinic_IdAndStatusOrderByIdDesc(clinicId, status)
                : complaintRepositoryEx.findByClinic_IdOrderByIdDesc(clinicId);
        return complaints.stream().map(ComplaintServiceEx::toDto).toList();
    }

    /** OWNER ONLY. ADJUST ⇒ reversal + corrected receipt (posted as OWNER_OVERRIDE). DISMISS ⇒ closed. */
    public ComplaintDtoEx resolve(Long clinicId, Long complaintId, ResolveComplaintVM vm) {
        ClinicMember owner = tenant.requireOwner(clinicId);
        PaymentComplaint complaint = complaintRepositoryEx
            .findOneByIdAndClinic_Id(complaintId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint not found"));
        if (complaint.getStatus() != ComplaintStatus.OPEN) {
            throw new BadRequestAlertException("Complaint is already resolved", "complaint", "alreadyresolved");
        }

        if (vm.getAction() == ResolveComplaintVM.Action.DISMISS) {
            complaint.setStatus(ComplaintStatus.DISMISSED);
        } else {
            if (vm.getAdjustedAmount() == null) {
                throw new BadRequestAlertException("adjustedAmount is required to ADJUST", "complaint", "missingamount");
            }
            Payment payment = complaint.getReceipt().getPayment();
            payments.applyCorrection(
                clinicId,
                payment.getId(),
                vm.getAdjustedAmount(),
                vm.getReason(),
                owner.getUserProfile(),
                TransactionKind.OWNER_OVERRIDE
            );
            complaint.setStatus(ComplaintStatus.RESOLVED_ADJUSTED);
            complaint.setResolutionTransaction(payment.getTransaction());
        }

        complaint.setResolvedBy(owner.getUserProfile());
        complaintRepositoryEx.save(complaint);
        afterCommit.run(() -> complaintSearchRepository.index(complaint));

        audit.record(
            complaint.getClinic(),
            owner.getUserProfile(),
            "PaymentComplaint",
            complaint.getId(),
            "RESOLVE_" + vm.getAction(),
            null,
            "reason=" + vm.getReason()
        );
        return toDto(complaint);
    }

    private static ComplaintDtoEx toDto(PaymentComplaint c) {
        Receipt r = c.getReceipt();
        return new ComplaintDtoEx(
            c.getId(),
            r != null ? r.getId() : null,
            r != null ? r.getReceiptNo() : null,
            r != null ? r.getAmount() : null,
            c.getClaimedAmount(),
            c.getNote(),
            c.getStatus(),
            c.getResolutionTransaction() != null ? c.getResolutionTransaction().getId() : null
        );
    }
}

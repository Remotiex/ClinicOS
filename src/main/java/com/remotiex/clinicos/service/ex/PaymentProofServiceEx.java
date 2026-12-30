package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.domain.Payment;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.repository.ex.PaymentRepositoryEx;
import com.remotiex.clinicos.service.ex.dto.ProofUploadDtoEx;
import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import com.remotiex.clinicos.web.rest.ex.vm.ProofUploadVM;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The screenshot of an InstaPay or wallet transfer, kept with the payment it proves. The payment is recorded first and
 * never waits for its screenshot.
 */
@Service
@Transactional
public class PaymentProofServiceEx {

    private static final MemberRole[] DESK = { MemberRole.OWNER, MemberRole.RECEPTIONIST };

    /** The picture types we take, with the ending their file gets. */
    private static final Map<String, String> TYPES = Map.of(
        "image/jpeg",
        "jpg",
        "image/png",
        "png",
        "image/webp",
        "webp",
        "image/heic",
        "heic"
    );

    private final TenantContextEx tenant;
    private final PaymentRepositoryEx payments;
    private final ProofStorageEx storage;
    private final AuditLogRecorderEx audit;

    public PaymentProofServiceEx(TenantContextEx tenant, PaymentRepositoryEx payments, ProofStorageEx storage, AuditLogRecorderEx audit) {
        this.tenant = tenant;
        this.payments = payments;
        this.storage = storage;
        this.audit = audit;
    }

    /** Where to upload the picture. Then {@link #attach} it. */
    @Transactional(readOnly = true)
    public ProofUploadDtoEx startUpload(Long clinicId, Long paymentId, ProofUploadVM vm) {
        tenant.requireMember(clinicId, DESK);
        load(clinicId, paymentId);
        requireEnabled();
        String ending = TYPES.get(vm.contentType());
        if (ending == null) {
            throw new BadRequestAlertException("Not a picture type we take", "payment", "prooftype");
        }
        String key = folder(clinicId, paymentId) + UUID.randomUUID() + "." + ending;
        return new ProofUploadDtoEx(key, storage.uploadLink(key, vm.contentType(), vm.bytes()));
    }

    public void attach(Long clinicId, Long paymentId, String key) {
        ClinicMember actor = tenant.requireMember(clinicId, DESK);
        Payment payment = load(clinicId, paymentId);
        requireEnabled();
        if (!key.startsWith(folder(clinicId, paymentId)) || !storage.exists(key)) {
            throw new BadRequestAlertException("The picture was not uploaded", "payment", "proofmissing");
        }
        String before = payment.getProofKey();
        payment.setProofKey(key);
        payments.save(payment);
        audit.record(
            payment.getClinic(),
            actor.getUserProfile(),
            "Payment",
            paymentId,
            before == null ? "ADD_PROOF" : "REPLACE_PROOF",
            null,
            "booking=" + payment.getBooking().getId()
        );
    }

    /** A link to the picture that works for a few minutes. */
    @Transactional(readOnly = true)
    public String view(Long clinicId, Long paymentId) {
        tenant.requireMember(clinicId, DESK);
        String key = load(clinicId, paymentId).getProofKey();
        if (key == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This payment has no screenshot");
        }
        requireEnabled();
        if (!storage.exists(key)) {
            throw new BadRequestAlertException("Old screenshots are deleted from the storage", "payment", "proofgone");
        }
        return storage.viewLink(key);
    }

    private static String folder(Long clinicId, Long paymentId) {
        return "clinics/" + clinicId + "/payments/" + paymentId + "/";
    }

    private void requireEnabled() {
        if (!storage.enabled()) {
            throw new BadRequestAlertException("Screenshots can't be uploaded on this server", "payment", "proofsoff");
        }
    }

    private Payment load(Long clinicId, Long paymentId) {
        return payments
            .findOneByIdAndClinic_Id(paymentId, clinicId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }
}

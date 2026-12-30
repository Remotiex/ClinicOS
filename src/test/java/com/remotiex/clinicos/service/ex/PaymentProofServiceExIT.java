package com.remotiex.clinicos.service.ex;

import static com.remotiex.clinicos.service.ex.BillingServiceExIT.assertRefused;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.remotiex.clinicos.domain.AuditLog;
import com.remotiex.clinicos.service.ex.dto.ProofUploadDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.ProofUploadVM;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

class PaymentProofServiceExIT extends AbstractVisitExIT {

    @MockitoBean
    private ProofStorageEx storage;

    @Autowired
    private PaymentProofServiceEx proofs;

    private Long payment;

    @BeforeEach
    void aPayment() {
        when(storage.enabled()).thenReturn(true);
        when(storage.uploadLink(anyString(), anyString(), anyLong())).thenReturn("https://upload");
        when(storage.viewLink(any())).thenReturn("https://view");
        payment = pay("300");
    }

    @Test
    void thePictureIsKeptWithThePayment() {
        assertThat(billing.summary(clinicId, bookingId).payments().getFirst().hasProof()).isFalse();
        ProofUploadDtoEx upload = proofs.startUpload(clinicId, payment, new ProofUploadVM("image/png", 10));
        assertThat(upload.key())
            .startsWith("clinics/" + clinicId + "/payments/" + payment + "/")
            .endsWith(".png");

        assertRefused("proofmissing", () -> proofs.attach(clinicId, payment, upload.key()));
        when(storage.exists(upload.key())).thenReturn(true);
        proofs.attach(clinicId, payment, upload.key());
        assertThat(billing.summary(clinicId, bookingId).payments().getFirst().hasProof()).isTrue();
        assertThat(proofs.view(clinicId, payment)).isEqualTo("https://view");
        proofs.attach(clinicId, payment, upload.key());
        when(storage.exists(upload.key())).thenReturn(false);
        assertRefused("proofgone", () -> proofs.view(clinicId, payment));
        assertThat(auditOf("Payment")).extracting(AuditLog::getAction).containsExactly("RECORD", "ADD_PROOF", "REPLACE_PROOF");
    }

    @Test
    void aPictureOfAnotherPaymentIsRefused() {
        when(storage.exists(anyString())).thenReturn(true);
        Long second = pay("10");
        String key = proofs.startUpload(clinicId, second, new ProofUploadVM("image/png", 10)).key();
        assertRefused("proofmissing", () -> proofs.attach(clinicId, payment, key));
        assertRefused("prooftype", () -> proofs.startUpload(clinicId, payment, new ProofUploadVM("image/svg+xml", 10)));
        when(storage.enabled()).thenReturn(false);
        assertRefused("proofsoff", () -> proofs.startUpload(clinicId, payment, new ProofUploadVM("image/png", 10)));
    }

    @Test
    void onlyTheDeskOfTheClinic() {
        assertThatThrownBy(() -> proofs.view(clinicId, payment)).isInstanceOf(ResponseStatusException.class);
        Long other = anotherClinic().getId();
        em.flush();
        assertForbidden(() -> proofs.view(other, payment));
        signIn(doctor);
        assertForbidden(() -> proofs.view(clinicId, payment));
        assertForbidden(() -> proofs.startUpload(clinicId, payment, new ProofUploadVM("image/png", 10)));
    }
}

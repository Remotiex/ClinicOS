package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PaymentProofServiceEx;
import com.remotiex.clinicos.service.ex.dto.ProofUploadDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AttachProofVM;
import com.remotiex.clinicos.web.rest.ex.vm.ProofUploadVM;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** The screenshot of a transfer: ask where to upload it, upload it there, then attach it to the payment. */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/payments/{paymentId}/proof")
public class PaymentProofResourceEx {

    private final PaymentProofServiceEx proofs;

    public PaymentProofResourceEx(PaymentProofServiceEx proofs) {
        this.proofs = proofs;
    }

    @PostMapping("/upload")
    public ProofUploadDtoEx startUpload(@PathVariable Long clinicId, @PathVariable Long paymentId, @Valid @RequestBody ProofUploadVM vm) {
        return proofs.startUpload(clinicId, paymentId, vm);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void attach(@PathVariable Long clinicId, @PathVariable Long paymentId, @Valid @RequestBody AttachProofVM vm) {
        proofs.attach(clinicId, paymentId, vm.key());
    }

    @GetMapping
    public Map<String, String> view(@PathVariable Long clinicId, @PathVariable Long paymentId) {
        return Map.of("url", proofs.view(clinicId, paymentId));
    }
}

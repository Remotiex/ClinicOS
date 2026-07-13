package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ComplaintServiceEx;
import com.remotiex.clinicos.service.ex.ReceiptServiceEx;
import com.remotiex.clinicos.service.ex.dto.ComplaintDtoEx;
import com.remotiex.clinicos.service.ex.dto.PublicReceiptDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.OpenComplaintVM;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * PUBLIC — what the patient opens from the receipt link. No login: the unguessable token IS the
 * credential. This is the surface that makes the anti-fraud loop close (FR-56–58).
 */
@RestController
@RequestMapping("/api/ex/public/receipts")
public class PublicReceiptResourceEx {

    private final ReceiptServiceEx receipts;
    private final ComplaintServiceEx complaints;

    public PublicReceiptResourceEx(ReceiptServiceEx receipts, ComplaintServiceEx complaints) {
        this.receipts = receipts;
        this.complaints = complaints;
    }

    /** The digital receipt: official price → discount → paid. */
    @GetMapping("/{token}")
    public PublicReceiptDtoEx view(@PathVariable String token) {
        return receipts.publicView(token);
    }

    /** "لو المبلغ غير صحيح اضغط هنا" — routes to the OWNER only, invisible to the receptionist. */
    @PostMapping("/{token}/complaints")
    public ResponseEntity<ComplaintDtoEx> complain(@PathVariable String token, @Valid @RequestBody OpenComplaintVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaints.openFromReceipt(token, vm));
    }
}

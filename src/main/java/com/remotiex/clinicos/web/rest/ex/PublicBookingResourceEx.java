package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PublicBookingServiceEx;
import com.remotiex.clinicos.service.ex.dto.PublicBookingDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.AcceptPolicyVM;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** PUBLIC: what the patient opens from the link in their booking message. The unguessable token is the credential. */
@RestController
@RequestMapping("/api/ex/public/bookings/{token}")
public class PublicBookingResourceEx {

    private final PublicBookingServiceEx bookings;

    public PublicBookingResourceEx(PublicBookingServiceEx bookings) {
        this.bookings = bookings;
    }

    @GetMapping
    public PublicBookingDtoEx view(@PathVariable String token) {
        return bookings.view(token);
    }

    /** 409 when the clinic published another policy meanwhile: load the page again and show that one. */
    @PostMapping("/accept-policy")
    public PublicBookingDtoEx acceptPolicy(@PathVariable String token, @Valid @RequestBody AcceptPolicyVM vm) {
        return bookings.acceptPolicy(token, vm.version());
    }
}

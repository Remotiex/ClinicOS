package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PaymobCallbackServiceEx;
import org.springframework.web.bind.annotation.*;

/** PUBLIC: Paymob reports payments and saved cards here. Its signature is the credential. */
@RestController
@RequestMapping("/api/ex/public/paymob")
public class PaymobCallbackResourceEx {

    private final PaymobCallbackServiceEx service;

    public PaymobCallbackResourceEx(PaymobCallbackServiceEx service) {
        this.service = service;
    }

    @PostMapping("/callback")
    public void callback(@RequestBody String body, @RequestParam(required = false) String hmac) {
        service.receive(body, hmac);
    }
}

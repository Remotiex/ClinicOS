package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.util.PhoneUtilEx;
import com.remotiex.clinicos.web.rest.AuthenticateController;
import com.remotiex.clinicos.web.rest.ex.vm.JwtResponseEx;
import com.remotiex.clinicos.web.rest.ex.vm.PhoneLoginVM;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Phone-based login. Accepts a raw Egyptian phone number, normalizes it to the canonical login, then
 * authenticates and issues a JWT — reusing JHipster's own token creation so behaviour matches
 * {@code /api/authenticate} exactly. Public; whitelisted in {@code SecurityConfiguration}.
 *
 * <p>This is the temporary password-based login. When OTP ships, the verify API will gate it.
 */
@RestController
@RequestMapping("/api/ex/auth")
public class AuthResourceEx {

    private static final Logger LOG = LoggerFactory.getLogger(AuthResourceEx.class);

    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final AuthenticateController authenticateController;

    public AuthResourceEx(AuthenticationManagerBuilder authenticationManagerBuilder, AuthenticateController authenticateController) {
        this.authenticationManagerBuilder = authenticationManagerBuilder;
        this.authenticateController = authenticateController;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseEx> login(@Valid @RequestBody PhoneLoginVM loginVM) {
        String login = PhoneUtilEx.normalizeEgyptianMobile(loginVM.getPhone());
        LOG.debug("REST phone login for {}", login);

        var authToken = new UsernamePasswordAuthenticationToken(login, loginVM.getPassword());
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = authenticateController.createToken(authentication, loginVM.isRememberMe());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBearerAuth(jwt);
        return new ResponseEntity<>(new JwtResponseEx(jwt), httpHeaders, HttpStatus.OK);
    }
}

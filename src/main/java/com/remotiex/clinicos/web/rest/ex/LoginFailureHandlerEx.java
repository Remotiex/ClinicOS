package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.security.UserNotActivatedException;
import com.remotiex.clinicos.web.rest.errors.ExceptionTranslator;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.NativeWebRequest;

/**
 * Gives every refused login the same answer, so that it doesn't reveal which phone numbers have an account.
 *
 * <p>{@link ExceptionTranslator} reports an exception's cause, which names an unknown user, and answers 500 for
 * a deactivated one. Applies to both {@code /api/authenticate} and {@code /api/ex/auth/login}.
 */
@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoginFailureHandlerEx {

    private final ExceptionTranslator exceptionTranslator;
    private final PasswordEncoder passwordEncoder;

    public LoginFailureHandlerEx(ExceptionTranslator exceptionTranslator, PasswordEncoder passwordEncoder) {
        this.exceptionTranslator = exceptionTranslator;
        this.passwordEncoder = passwordEncoder;
    }

    @ExceptionHandler
    public ResponseEntity<Object> handleBadCredentials(BadCredentialsException ex, NativeWebRequest request) {
        return exceptionTranslator.handleAnyException(ex.getCause() == null ? ex : badCredentials(), request);
    }

    @ExceptionHandler
    public ResponseEntity<Object> handleInternalFailure(InternalAuthenticationServiceException ex, NativeWebRequest request) {
        if (!(ex.getCause() instanceof UserNotActivatedException)) {
            return exceptionTranslator.handleAnyException(ex, request); // a real fault, such as the database being down
        }
        // The password was never checked. Spend the same time, or the quick answer gives the account away.
        passwordEncoder.encode("not-a-password");
        return exceptionTranslator.handleAnyException(badCredentials(), request);
    }

    private static BadCredentialsException badCredentials() {
        return new BadCredentialsException("Bad credentials");
    }
}

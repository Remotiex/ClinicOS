package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.SubscriptionReadOnlyServiceEx;
import com.remotiex.clinicos.web.rest.errors.ErrorConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import tech.jhipster.web.rest.errors.ProblemDetailWithCause.ProblemDetailWithCauseBuilder;

/**
 * Refuses changes to a clinic that hasn't paid for ClinicOS, with {@code 402 error.subscriptionreadonly}. It guards
 * every clinic endpoint, so a new one is refused unless {@code ReadOnlyConfigurationEx} lets it through.
 */
@Component
public class ReadOnlyInterceptorEx implements HandlerInterceptor {

    private static final Set<String> READS = Set.of(HttpMethod.GET.name(), HttpMethod.HEAD.name(), HttpMethod.OPTIONS.name());

    private final SubscriptionReadOnlyServiceEx readOnly;

    public ReadOnlyInterceptorEx(SubscriptionReadOnlyServiceEx readOnly) {
        this.readOnly = readOnly;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!READS.contains(request.getMethod()) && readOnly.appliesToCaller(clinicId(request))) {
            throw new ErrorResponseException(
                HttpStatus.PAYMENT_REQUIRED,
                ProblemDetailWithCauseBuilder.instance()
                    .withStatus(HttpStatus.PAYMENT_REQUIRED.value())
                    .withType(ErrorConstants.DEFAULT_TYPE)
                    .withDetail("This clinic is read-only until its ClinicOS subscription is paid")
                    .withProperty("message", "error.subscriptionreadonly")
                    .withProperty("params", "subscription")
                    .build(),
                null
            );
        }
        return true;
    }

    /** The clinic being changed. Copying names two clinics and changes only the target. */
    private static Long clinicId(HttpServletRequest request) {
        Map<?, ?> variables = (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        Object id = variables.containsKey("clinicId") ? variables.get("clinicId") : variables.get("targetClinicId");
        if (id == null) {
            throw new IllegalStateException("No clinic id in " + request.getRequestURI());
        }
        try {
            return Long.valueOf(id.toString());
        } catch (NumberFormatException e) {
            return null; // not a clinic; the endpoint answers 400
        }
    }
}

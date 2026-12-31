package com.remotiex.clinicos.config.ex;

import com.remotiex.clinicos.web.rest.ex.ReadOnlyInterceptorEx;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** What a clinic can still change while it is read-only. Everything else under a clinic is refused. */
@Configuration
public class ReadOnlyConfigurationEx implements WebMvcConfigurer {

    private static final String CLINIC = "/api/ex/clinics/*";

    private final ReadOnlyInterceptorEx interceptor;

    public ReadOnlyConfigurationEx(ReadOnlyInterceptorEx interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry
            .addInterceptor(interceptor)
            .addPathPatterns(CLINIC + "/**")
            .excludePathPatterns(
                CLINIC + "/subscription/**", // paying is the way out
                CLINIC + "/staff/*/status", // a smaller plan can need fewer active staff first
                CLINIC + "/day-close", // the last day's cash still has to be counted
                CLINIC + "/complaints/*/resolve", // patients can still complain about a receipt
                CLINIC + "/notices/*/read"
            );
    }
}

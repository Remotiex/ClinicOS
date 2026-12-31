package com.remotiex.clinicos.config.ex;

import static com.remotiex.clinicos.security.AuthoritiesConstants.ADMIN;
import static com.remotiex.clinicos.security.ex.AuthoritiesConstantsEx.*;
import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Our own access rules. They run before the generated {@code SecurityConfiguration}, which JHipster overwrites
 * on regeneration, and cover only the paths in {@link #PATHS}. Everything else, such as the clinic endpoints
 * under {@code /api/ex/**}, still goes through the generated rules and needs a signed-in user.
 *
 * <p>A path listed here never reaches the generated rules, so each one needs a rule below; the rest is refused.
 */
@Configuration
public class SecurityConfigurationEx {

    private static final String[] PATHS = {
        "/api/ex/public/**",
        "/api/ex/onboarding",
        "/api/ex/auth/login",
        "/api/ex/staff-account/**",
        "/api/admin/ex/**",
        "/api/register",
        "/api/activate",
    };

    @Bean
    @Order(1)
    public SecurityFilterChain exFilterChain(HttpSecurity http) {
        http.securityMatcher(PATHS)
            .cors(withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz ->
                // prettier-ignore
                authz
                    // Clinic owner signup and phone login.
                    .requestMatchers(HttpMethod.POST, "/api/ex/onboarding", "/api/ex/auth/login").permitAll()
                    // The patient's receipt link and "amount is wrong" form. The unguessable token is the credential.
                    .requestMatchers("/api/ex/public/**").permitAll()
                    // Choosing a password at the first sign-in.
                    .requestMatchers("/api/ex/staff-account/**").hasAnyAuthority(ADMIN_PENDING, OPS_PENDING, MANAGEMENT_PENDING)
                    // The console. Management only looks, and not at who did what.
                    .requestMatchers(
                        HttpMethod.GET, "/api/admin/ex/clinics", "/api/admin/ex/clinics/*/overview", "/api/admin/ex/clinics/*/activity",
                        "/api/admin/ex/clinics/*/subscription", "/api/admin/ex/packages", "/api/admin/ex/packages/*",
                        "/api/admin/ex/packages/*/moves", "/api/admin/ex/features", "/api/admin/ex/app-releases",
                        "/api/admin/ex/subscription-settings"
                    ).hasAnyAuthority(ADMIN, OPS, MANAGEMENT)
                    .requestMatchers(
                        HttpMethod.GET, "/api/admin/ex/clinics/*/audit", "/api/admin/ex/attention", "/api/admin/ex/messages"
                    ).hasAnyAuthority(ADMIN, OPS)
                    .requestMatchers(HttpMethod.GET, "/api/admin/ex/dashboard").hasAnyAuthority(ADMIN, MANAGEMENT)
                    .requestMatchers("/api/admin/ex/notices/**").hasAnyAuthority(ADMIN, OPS)
                    .requestMatchers("/api/admin/ex/clinics/*/staff/**", "/api/admin/ex/clinics/*/subscription/**").hasAnyAuthority(ADMIN, OPS)
                    .requestMatchers("/api/admin/ex/**").hasAuthority(ADMIN)
                    // Includes /api/register and /api/activate: JHipster's registration is closed.
                    .anyRequest().denyAll()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions ->
                exceptions
                    .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                    .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));
        return http.build();
    }
}

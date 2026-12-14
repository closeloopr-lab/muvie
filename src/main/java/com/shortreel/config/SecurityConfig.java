package com.shortreel.config;

import com.shortreel.security.admin.AdminAuthEntryPoint;
import com.shortreel.security.admin.AdminJwtAuthenticationFilter;
import com.shortreel.security.admin.AdminJwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Two independent Spring Security filter chains:
 *
 *  1. adminFilterChain (@Order(1), matched to /admin/**) — the internal
 *     admin/upload tool's own auth: stateless JWT bearer tokens (see
 *     AdminJwtService / AdminJwtAuthenticationFilter), nothing shared with
 *     the mobile client's auth. POST /admin/auth/login is the only
 *     unauthenticated endpoint in this chain; everything else under
 *     /admin/** requires a valid admin JWT.
 *
 *  2. defaultFilterChain (@Order(2), everything else) — the original
 *     starter-permissive config for the 330-endpoint client surface.
 *     Real user authentication there (if ever added) is independent of
 *     this and still TBD; request-signature verification (RequestSigningFilter)
 *     is also independent of both chains — it's a transport-integrity/
 *     anti-tamper layer, not user authentication, and it explicitly never
 *     applies to /admin/** (see RequestSigningFilter.shouldNotFilter).
 *
 * Spring Security evaluates filter chains in @Order and picks the first
 * whose securityMatcher matches the request, so a /quint/** request never
 * touches the admin chain (or its JWT filter) at all, and vice versa.
 */
@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http, AdminJwtService adminJwtService) throws Exception {
        AdminJwtAuthenticationFilter jwtFilter = new AdminJwtAuthenticationFilter(adminJwtService);

        http
            .securityMatcher("/admin/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new AdminAuthEntryPoint()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/admin/auth/login").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    /** For AdminUser password storage/verification (login, bootstrap). Not used anywhere in the client-facing auth surface. */
    @Bean
    public PasswordEncoder adminPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

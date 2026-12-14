package com.shortreel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Starter-permissive config so the skeleton runs immediately.
 * Replace with real auth (JWT bearer tokens via jjwt, already on the classpath)
 * before this goes anywhere near production — this intentionally does NOT
 * implement login/signup yet, since that depends on whether you want
 * device-based anonymous accounts (common for this app category, lets people
 * start watching with zero friction) or email/phone accounts.
 *
 * Note: request-signature verification (see RequestSigningFilter) is
 * independent of this and always runs on /api/** regardless of what's
 * configured here — it's a transport-integrity/anti-tamper layer, not user
 * authentication. Spring Boot auto-registers it as a servlet filter because
 * it's a @Component extending OncePerRequestFilter; nothing further to wire
 * up here.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}

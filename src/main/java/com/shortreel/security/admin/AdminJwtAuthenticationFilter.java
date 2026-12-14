package com.shortreel.security.admin;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authenticates requests under /admin/** using the admin tool's own JWT
 * (see AdminJwtService) — never the mobile client's signing headers, and
 * never session/device tokens from AuthService.
 *
 * Deliberately NOT a @Component: Spring Boot auto-registers any
 * OncePerRequestFilter bean as a container-wide servlet filter (that's how
 * RequestSigningFilter reaches /quint/** etc. with zero extra wiring) —
 * exactly what this filter must avoid, since it's meant to run only on the
 * dedicated /admin/** SecurityFilterChain. SecurityConfig instantiates it
 * directly and wires it in with .addFilterBefore(), scoped to that chain's
 * securityMatcher("/admin/**") alone.
 *
 * On a missing/invalid/expired token this simply leaves the request
 * unauthenticated and lets Spring Security's own access-decision
 * (authorizeHttpRequests().anyRequest().authenticated() in the admin
 * chain) reject it — it does not short-circuit the filter chain itself,
 * so POST /admin/auth/login (permitAll, no token yet) still reaches its
 * controller.
 */
public class AdminJwtAuthenticationFilter extends OncePerRequestFilter {

    private final AdminJwtService jwtService;

    public AdminJwtAuthenticationFilter(AdminJwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring("Bearer ".length());
            Claims claims = jwtService.verify(token);
            if (claims != null) {
                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        chain.doFilter(request, response);
    }
}

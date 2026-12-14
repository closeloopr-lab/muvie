package com.shortreel.controller.admin;

import com.shortreel.dto.admin.AdminLoginRequestDto;
import com.shortreel.dto.admin.AdminLoginResponseDto;
import com.shortreel.model.AdminUser;
import com.shortreel.repository.AdminUserRepository;
import com.shortreel.security.admin.AdminJwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * POST /admin/auth/login — the only unauthenticated endpoint in the
 * /admin/** namespace (see SecurityConfig.adminFilterChain). Issues the
 * admin tool's own JWT; unrelated to the mobile client's device/session
 * auth (AuthController/AuthService) or the RSA signing handshake.
 */
@RestController
public class AdminAuthController {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminJwtService jwtService;

    public AdminAuthController(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder, AdminJwtService jwtService) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/admin/auth/login")
    public AdminLoginResponseDto login(@RequestBody AdminLoginRequestDto request) {
        AdminUser user = adminUserRepository.findByUsername(request.username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials"));

        if (!passwordEncoder.matches(request.password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials");
        }

        String token = jwtService.issueToken(user.getId(), user.getUsername());
        return new AdminLoginResponseDto(token, jwtService.getTtlSeconds());
    }
}

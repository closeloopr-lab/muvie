package com.shortreel.config;

import com.shortreel.model.AdminUser;
import com.shortreel.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Dev-convenience bootstrap: if the admin_user table is empty at startup,
 * create one AdminUser from shortreel.admin.bootstrap-username /
 * bootstrap-password (see application.yml). v1 has no admin-registration
 * endpoint (multi-admin is explicitly phase 2), so without this there
 * would be no way to log into the admin tool on a fresh database at all.
 *
 * Same defensive pattern this project already uses elsewhere (see
 * RsaKeyPairProvider's throwaway-keypair fallback): fine for a single
 * local dev instance, not meant to be the real production bootstrap story
 * — change the bootstrap password via env var, and change it again inside
 * the tool, before this goes anywhere near production.
 */
@Component
public class AdminUserBootstrap implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserBootstrap.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String bootstrapUsername;
    private final String bootstrapPassword;

    public AdminUserBootstrap(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${shortreel.admin.bootstrap-username}") String bootstrapUsername,
            @Value("${shortreel.admin.bootstrap-password}") String bootstrapPassword) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapUsername = bootstrapUsername;
        this.bootstrapPassword = bootstrapPassword;
    }

    @Override
    public void run(String... args) {
        if (adminUserRepository.count() > 0) {
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setUsername(bootstrapUsername);
        admin.setPasswordHash(passwordEncoder.encode(bootstrapPassword));
        adminUserRepository.save(admin);
        log.warn("No AdminUser existed — bootstrapped one from shortreel.admin.bootstrap-* config "
                + "(username='{}'). Change this password immediately via a real deployment, and "
                + "set SHORTREEL_ADMIN_BOOTSTRAP_PASSWORD rather than relying on the default.", bootstrapUsername);
    }
}

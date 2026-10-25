package org.tcgivent.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.tcgivent.model.Account;
import org.tcgivent.model.Role;
import org.tcgivent.repository.AccountRepository;

import java.nio.charset.StandardCharsets;

@ApplicationScoped
public class AdminPasswordInitializer {

    private static final String ADMIN_EMAIL = "admin@tcgivent.it";

    @ConfigProperty(name = "app.admin.password")
    String adminPassword;

    @Inject
    AccountRepository accountRepository;

    @Transactional
    void syncAdminPasswordFromConfiguration(@Observes StartupEvent event) {
        int passwordBytes = adminPassword.getBytes(StandardCharsets.UTF_8).length;
        if (adminPassword.length() < 12 || passwordBytes > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD deve avere almeno 12 caratteri e non superare 72 byte UTF-8");
        }

        Account admin = Account.findByEmail(ADMIN_EMAIL);
        if (admin == null || admin.role != Role.ADMIN) return;
        if (BcryptUtil.matches(adminPassword, admin.passwordHash)) return;

        admin.passwordHash = BcryptUtil.bcryptHash(adminPassword);
        accountRepository.persist(admin);
    }
}

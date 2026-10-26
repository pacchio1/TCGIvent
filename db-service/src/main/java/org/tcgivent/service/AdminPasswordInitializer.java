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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@ApplicationScoped
public class AdminPasswordInitializer {

    private static final String ADMIN_EMAIL = "admin@tcgivent.it";

    @ConfigProperty(name = "app.admin.password-file")
    Optional<String> adminPasswordFile;

    @ConfigProperty(name = "app.admin.password")
    Optional<String> adminPassword;

    @Inject
    AccountRepository accountRepository;

    @Transactional
    void syncAdminPasswordFromConfiguration(@Observes StartupEvent event) {
        String password = resolvePassword();
        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.length() < 12 || passwordBytes > 72) {
            throw new IllegalStateException("La password admin deve avere almeno 12 caratteri e non superare 72 byte UTF-8");
        }

        Account admin = Account.findByEmail(ADMIN_EMAIL);
        if (admin == null || admin.role != Role.ADMIN) return;
        if (BcryptUtil.matches(password, admin.passwordHash)) {
            if (!admin.passwordHash.startsWith("$2a$" + AuthService.BCRYPT_COST + "$")) {
                admin.passwordHash = BcryptUtil.bcryptHash(password, AuthService.BCRYPT_COST);
                accountRepository.persist(admin);
            }
            return;
        }

        admin.passwordHash = BcryptUtil.bcryptHash(password, AuthService.BCRYPT_COST);
        accountRepository.persist(admin);
    }

    private String resolvePassword() {
        if (adminPasswordFile.isPresent() && !adminPasswordFile.get().isBlank()) {
            String path = adminPasswordFile.get();
            try {
                return Files.readString(Path.of(path), StandardCharsets.UTF_8)
                        .replaceAll("[\\r\\n]+$", "");
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Impossibile leggere ADMIN_PASSWORD_FILE: " + path, e);
            }
        }
        if (adminPassword.isPresent() && !adminPassword.get().isBlank()) {
            return adminPassword.get();
        }
        throw new IllegalStateException(
                "Password admin non configurata: fornirla tramite Docker secret (ADMIN_PASSWORD_FILE)");
    }
}

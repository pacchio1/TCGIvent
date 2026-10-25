package org.tcgivent.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;
import org.tcgivent.dto.LoginRequest;
import org.tcgivent.dto.RegisterHostRequest;
import org.tcgivent.dto.RegisterUserRequest;
import org.tcgivent.model.Account;
import org.tcgivent.model.Game;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.Role;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.AccountRepository;
import org.tcgivent.repository.GameRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;

import java.time.Duration;
import java.time.Instant;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class AuthService {

    public static final String ISSUER = "tcgivent";
    public static final String AUDIENCE = "tcgivent-api";

    @ConfigProperty(name = "app.jwt.private-key-path")
    String privateKeyPath;

    @Inject
    AccountRepository accountRepository;

    @Inject
    UserProfileRepository userProfileRepository;

    @Inject
    HostProfileRepository hostProfileRepository;

    @Inject
    GameRepository gameRepository;

    @Transactional
    public IssuedToken registerUser(RegisterUserRequest req) {
        requireFreeEmail(req.email());
        if (UserProfile.existsUsername(req.username())) {
            throw new ClientErrorException("Username già in uso", Response.Status.CONFLICT);
        }
        Account account = new Account();
        account.email = req.email().toLowerCase();
        account.passwordHash = BcryptUtil.bcryptHash(req.password());
        account.role = Role.USER;
        account.createdAt = Instant.now();
        accountRepository.persist(account);

        UserProfile profile = new UserProfile();
        profile.account = account;
        profile.username = req.username();
        profile.firstName = req.firstName().trim();
        profile.lastName = req.lastName().trim();
        profile.city = req.city();
        if (req.favoriteGameIds() != null) {
            profile.favoriteGames.addAll(loadGames(req.favoriteGameIds()));
        }
        userProfileRepository.persist(profile);

        return issueToken(account);
    }

    @Transactional
    public IssuedToken registerHost(RegisterHostRequest req) {
        requireFreeEmail(req.email());
        Account account = new Account();
        account.email = req.email().toLowerCase();
        account.passwordHash = BcryptUtil.bcryptHash(req.password());
        account.role = Role.HOST;
        account.createdAt = Instant.now();
        accountRepository.persist(account);

        HostProfile profile = new HostProfile();
        profile.account = account;
        profile.firstName = req.firstName();
        profile.lastName = req.lastName();
        profile.birthDate = req.birthDate();
        profile.storeName = req.storeName();
        profile.city = req.city();
        profile.address = req.address();
        profile.taxCode = req.taxCode();
        profile.phone = req.phone();
        hostProfileRepository.persist(profile);

        return issueToken(account);
    }

    @Transactional
    public IssuedToken login(LoginRequest req) {
        Account account = Account.findByEmail(req.email());
        if (account == null || !BcryptUtil.matches(req.password(), account.passwordHash)) {
            throw new ClientErrorException("Credenziali non valide", Response.Status.UNAUTHORIZED);
        }
        if (account.banned) {
            throw new ClientErrorException("Il tuo account è sospeso. Contatta l'assistenza.",
                    Response.Status.FORBIDDEN);
        }
        account.lastLoginAt = Instant.now();
        return issueToken(account);
    }

    private void requireFreeEmail(String email) {
        if (Account.findByEmail(email) != null) {
            throw new ClientErrorException("Email già registrata", Response.Status.CONFLICT);
        }
    }

    private List<Game> loadGames(List<Long> ids) {
        List<Game> games = gameRepository.list("id in ?1", ids);
        if (games.size() != ids.size()) {
            throw new BadRequestException("Uno o più giochi non esistono");
        }
        return games;
    }

    private IssuedToken issueToken(Account account) {
        String keyPem;
        try {
            keyPem = Files.readString(Path.of(privateKeyPath), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        java.security.PrivateKey privateKey = io.smallrye.jwt.util.KeyUtils.tryAsPemSigningPrivateKey(
                keyPem, io.smallrye.jwt.algorithm.SignatureAlgorithm.RS256);
        Instant issuedAt = Instant.now();
        long expiresAt = issuedAt.plus(Duration.ofDays(1)).getEpochSecond();
        String token = Jwt.issuer(ISSUER)
                .subject(account.id.toString())
                .claim("aud", AUDIENCE)
                .upn(account.email)
                .groups(Set.of(account.role.name()))
                .claim("aid", account.id)
                .claim("jti", UUID.randomUUID().toString())
                .claim("iat", issuedAt.getEpochSecond())
                .expiresAt(expiresAt)
                .sign(privateKey);
        return new IssuedToken(token, account.role.name(), account.id, expiresAt);
    }

    public record IssuedToken(String token, String role, Long accountId, long expiresAt) {}
}

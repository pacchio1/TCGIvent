package org.tcgivent.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.tcgivent.model.LoginAttempt;
import org.tcgivent.model.LoginRateLimitMutex;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class LoginRateLimitService {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    /** Number of per-identifier lock buckets; must match the migration seeding login_rate_limit_mutex. */
    private static final int BUCKET_COUNT = 64;

    @Transactional
    public Reservation reserveAttempt(String email) {
        String identifierHash = hash(email);
        // Lock only the bucket this identifier maps to, never a single global row:
        // concurrent logins from different emails take different lock rows and run in
        // parallel, while logins from the same email still serialize, closing the race
        // where two parallel attempts for an already-throttled email both slip through.
        Long bucketId = bucketLockId(identifierHash);
        LoginRateLimitMutex mutex = LoginRateLimitMutex.findById(bucketId, LockModeType.PESSIMISTIC_WRITE);
        if (mutex == null) throw new IllegalStateException("Bucket rate limit login non inizializzato: " + bucketId);

        Instant now = Instant.now();
        Instant cutoff = now.minus(WINDOW);
        LoginAttempt.delete("attemptedAt < ?1", cutoff);

        List<LoginAttempt> recent = LoginAttempt.find(
                "identifierHash = ?1 and attemptedAt >= ?2 order by attemptedAt asc",
                identifierHash, cutoff).list();
        if (recent.size() >= MAX_FAILURES) {
            long seconds = Duration.between(now, recent.getFirst().attemptedAt.plus(WINDOW)).toSeconds();
            int retryAfter = (int) Math.max(1, Math.min(Integer.MAX_VALUE, seconds + 1));
            return new Reservation(null, retryAfter);
        }

        LoginAttempt attempt = new LoginAttempt();
        attempt.identifierHash = identifierHash;
        attempt.attemptedAt = now;
        attempt.persistAndFlush();
        return new Reservation(attempt.id, 0);
    }

    @Transactional
    public void clearReservation(Long attemptId, String email) {
        LoginAttempt.delete("id = ?1 and identifierHash = ?2", attemptId, hash(email));
    }

    /**
     * Maps an identifier to one of the seeded lock-bucket ids. Bucket ids are 1-based
     * ({@code 1..BUCKET_COUNT}) to match the primary keys seeded in the migration.
     * The mapping depends only on the identifier itself, so the same email always
     * locks the same bucket.
     */
    private Long bucketLockId(String identifierHash) {
        int index = Math.floorMod(identifierHash.hashCode(), BUCKET_COUNT);
        return (long) index + 1;
    }

    private String hash(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(normalized.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 non disponibile", e);
        }
    }

    public record Reservation(Long attemptId, int retryAfterSeconds) {
        public boolean limited() { return retryAfterSeconds > 0; }
    }
}

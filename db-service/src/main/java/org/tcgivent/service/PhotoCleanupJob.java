package org.tcgivent.service;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;
import org.tcgivent.model.Event;
import org.tcgivent.model.LoginAttempt;
import org.tcgivent.model.UserProfile;

import java.io.IOException;
import java.time.Instant;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@ApplicationScoped
public class PhotoCleanupJob {

    private static final Logger LOG = Logger.getLogger(PhotoCleanupJob.class);

    @Inject
    PhotoService photoService;

    @Scheduled(every = "24h", delayed = "1m")
    @Transactional
    void removeExpiredPhotos() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Instant inactiveSince = LocalDate.now(ZoneOffset.UTC).minusYears(5)
                .atStartOfDay(ZoneOffset.UTC).toInstant();

        for (Event event : Event.<Event>list("dateTime < ?1 and photoPath is not null", now)) {
            if (deletePhoto(event.photoPath)) event.photoPath = null;
        }

        for (UserProfile profile : UserProfile.<UserProfile>list(
                "photoPath is not null and coalesce(account.lastLoginAt, account.createdAt) < ?1", inactiveSince)) {
            if (deletePhoto(profile.photoPath)) profile.photoPath = null;
        }
    }

    @Scheduled(every = "1h")
    @Transactional
    void removeExpiredLoginAttempts() {
        LoginAttempt.delete("attemptedAt < ?1", Instant.now().minus(Duration.ofMinutes(15)));
    }

    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    void deleteExpiredEvents() {
        LocalDateTime cutoff = LocalDate.now(ZoneOffset.UTC).minusDays(1).atTime(1, 0);
        Event.delete("dateTime < ?1", cutoff);
    }

    private boolean deletePhoto(String path) {
        try {
            photoService.deleteStored(path);
            return true;
        } catch (IOException | RuntimeException e) {
            LOG.errorf(e, "Impossibile rimuovere l'immagine %s", path);
            return false;
        }
    }
}

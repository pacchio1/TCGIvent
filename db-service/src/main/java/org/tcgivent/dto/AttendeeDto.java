package org.tcgivent.dto;

import java.time.Instant;
import java.time.LocalDate;

public record AttendeeDto(Long accountId, String username, String firstName, String lastName, LocalDate birthDate, String playerId, Instant signedAt) {
}

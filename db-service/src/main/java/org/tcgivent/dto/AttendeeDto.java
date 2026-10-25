package org.tcgivent.dto;

import java.time.Instant;

public record AttendeeDto(Long accountId, String username, String firstName, String lastName, Instant signedAt) {
}

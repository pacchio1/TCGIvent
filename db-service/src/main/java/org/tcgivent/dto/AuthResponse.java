package org.tcgivent.dto;

public record AuthResponse(String role, Long accountId, long expiresAt) {
}

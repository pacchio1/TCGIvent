package org.tcgivent.dto;

public record AccountAdminDto(
        Long accountId,
        String email,
        String role,
        boolean banned,
        String displayName) {
}

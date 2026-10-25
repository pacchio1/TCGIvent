package org.tcgivent.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record UpdateUserRequest(
        @NotBlank String username,
        @NotBlank String firstName,
        @NotBlank String lastName,
        String city,
        List<Long> favoriteGameIds) {
}

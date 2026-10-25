package org.tcgivent.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RegisterUserRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String username,
        @NotBlank String firstName,
        @NotBlank String lastName,
        String city,
        List<Long> favoriteGameIds) {
}

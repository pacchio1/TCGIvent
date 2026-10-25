package org.tcgivent.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String title,
        String description,
        @NotNull @FutureOrPresent LocalDateTime dateTime,
        @NotBlank String city,
        @NotBlank String address,
        @NotNull @Positive java.math.BigDecimal price,
        @NotNull @Positive Integer maxParticipants,
        Long gameId) {
}

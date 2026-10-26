package org.tcgivent.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        @NotNull @FutureOrPresent LocalDateTime dateTime,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) java.math.BigDecimal price,
        @NotNull @Positive @Max(10000) Integer maxParticipants,
        Long gameId) {
}

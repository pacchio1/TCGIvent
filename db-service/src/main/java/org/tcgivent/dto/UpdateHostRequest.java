package org.tcgivent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record UpdateHostRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull @Past LocalDate birthDate,
        @NotBlank String storeName,
        @NotBlank String city,
        @NotBlank String address,
        @NotBlank String taxCode,
        @NotBlank String phone) {
}

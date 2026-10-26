package org.tcgivent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateHostRequest(
        @NotBlank @Size(max = 150) String storeName,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 255) String address,
        @NotBlank @Size(max = 32) String taxCode,
        @NotBlank @Size(max = 32) String phone) {
}

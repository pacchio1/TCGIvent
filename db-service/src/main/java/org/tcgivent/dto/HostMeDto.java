package org.tcgivent.dto;

import java.time.LocalDate;

public record HostMeDto(
        Long accountId,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String storeName,
        String city,
        String address,
        String taxCode,
        String phone) {
}

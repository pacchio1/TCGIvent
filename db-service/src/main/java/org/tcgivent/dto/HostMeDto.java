package org.tcgivent.dto;

public record HostMeDto(
        Long accountId,
        String storeName,
        String city,
        String address,
        String taxCode,
        String phone) {
}

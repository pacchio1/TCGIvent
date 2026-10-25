package org.tcgivent.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SignupDto(
        Long eventId,
        String eventTitle,
        LocalDateTime eventDateTime,
        String storeName,
        String city,
        BigDecimal priceAtSignup) {
}

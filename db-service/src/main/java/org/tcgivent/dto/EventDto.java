package org.tcgivent.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventDto(
        Long id,
        String title,
        String description,
        LocalDateTime dateTime,
        String city,
        String address,
        BigDecimal price,
        Integer maxParticipants,
        Long attendeesCount,
        String photoPath,
        Long gameId,
        String gameName,
        Long hostAccountId,
        String storeName) {
}

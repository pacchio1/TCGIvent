package org.tcgivent.dto;

import java.time.LocalDate;
import java.util.List;

public record UserMeDto(Long accountId, String username, String firstName, String lastName, LocalDate birthDate, String playerId, String city, String photoPath, List<GameDto> favoriteGames) {
}

package org.tcgivent.dto;

import java.util.List;

public record UserMeDto(Long accountId, String username, String firstName, String lastName, String city, String photoPath, List<GameDto> favoriteGames) {
}

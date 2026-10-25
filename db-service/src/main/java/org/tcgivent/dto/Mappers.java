package org.tcgivent.dto;

import org.tcgivent.model.Event;
import org.tcgivent.model.Game;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;

import java.util.List;

public class Mappers {

    private Mappers() {
    }

    public static GameDto toDto(Game game) {
        return new GameDto(game.id, game.name);
    }

    public static UserMeDto toDto(UserProfile profile) {
        List<GameDto> games = profile.favoriteGames.stream().map(Mappers::toDto).toList();
        return new UserMeDto(profile.account.id, profile.username, profile.firstName, profile.lastName, profile.city, profile.photoPath, games);
    }

    public static HostMeDto toDto(HostProfile profile) {
        return new HostMeDto(
                profile.account.id,
                profile.firstName,
                profile.lastName,
                profile.birthDate,
                profile.storeName,
                profile.city,
                profile.address,
                profile.taxCode,
                profile.phone);
    }

    public static EventDto toDto(Event event, long attendeesCount) {
        return new EventDto(
                event.id,
                event.title,
                event.description,
                event.dateTime,
                event.city,
                event.address,
                event.price,
                event.maxParticipants,
                attendeesCount,
                event.photoPath,
                event.game != null ? event.game.id : null,
                event.game != null ? event.game.name : null,
                event.host.id,
                event.storeName);
    }
}

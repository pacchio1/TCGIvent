package org.tcgivent.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.tcgivent.dto.GameDto;
import org.tcgivent.dto.GameIdsRequest;
import org.tcgivent.dto.EventDto;
import org.tcgivent.dto.HostMeDto;
import org.tcgivent.dto.Mappers;
import org.tcgivent.dto.SignupDto;
import org.tcgivent.dto.UpdateHostRequest;
import org.tcgivent.dto.UpdateUserRequest;
import org.tcgivent.dto.UserMeDto;
import org.tcgivent.model.EventSignup;
import org.tcgivent.model.Event;
import org.tcgivent.model.Game;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.EventSignupRepository;
import org.tcgivent.repository.EventRepository;
import org.tcgivent.repository.GameRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;
import org.tcgivent.service.CurrentUserService;
import org.tcgivent.service.PhotoService;

import static org.tcgivent.dto.Mappers.toDto;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Path("/api/me")
@Produces(MediaType.APPLICATION_JSON)
@io.quarkus.security.Authenticated
public class MeResource {

    @Inject
    CurrentUserService currentUser;

    @Inject
    UserProfileRepository userProfileRepository;

    @Inject
    HostProfileRepository hostProfileRepository;

    @Inject
    GameRepository gameRepository;

    @Inject
    EventSignupRepository eventSignupRepository;

    @Inject
    EventRepository eventRepository;

    @Inject
    PhotoService photoService;

    @GET
    public Object me() {
        if (currentUser.userProfile() != null) {
            return toDto(currentUser.userProfile());
        }
        HostProfile hostProfile = currentUser.hostProfile();
        if (hostProfile != null) {
            return toDto(hostProfile);
        }
        // l'admin non ha un profilo utente/host
        return java.util.Map.of("accountId", currentUser.accountId(), "role", "ADMIN");
    }

    @PUT
    @Path("/user")
    @RolesAllowed("USER")
    @Transactional
    public UserMeDto updateUser(@Valid UpdateUserRequest req) {
        UserProfile profile = currentUser.requireUserProfile();
        if (!profile.username.equals(req.username()) && UserProfile.existsUsername(req.username())) {
            throw new BadRequestException("Username già in uso");
        }
        profile.username = req.username();
        profile.firstName = req.firstName().trim();
        profile.lastName = req.lastName().trim();
        profile.birthDate = req.birthDate();
        profile.playerId = req.playerId();
        profile.city = req.city();
        if (req.favoriteGameIds() != null) {
            List<Game> games = gameRepository.list("id in ?1", req.favoriteGameIds());
            if (games.size() != req.favoriteGameIds().size()) {
                throw new BadRequestException("Uno o più giochi non esistono");
            }
            profile.favoriteGames = new HashSet<>(games);
        }
        userProfileRepository.persist(profile);
        return toDto(profile);
    }

    @PUT
    @Path("/host")
    @RolesAllowed("HOST")
    @Transactional
    public HostMeDto updateHost(@Valid UpdateHostRequest req) {
        HostProfile profile = currentUser.requireHostProfile();
        profile.storeName = req.storeName();
        profile.city = req.city();
        profile.address = req.address();
        profile.taxCode = req.taxCode();
        profile.phone = req.phone();
        hostProfileRepository.persist(profile);
        return toDto(profile);
    }

    @POST
    @Path("/photo")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed("USER")
    @Transactional
    public Map<String, String> uploadPhoto(@Valid PhotoUploadRequest req) throws IOException {
        UserProfile profile = currentUser.requireUserProfile();
        profile.photoPath = photoService.saveBase64("profile", req.data(), req.contentType());
        userProfileRepository.persist(profile);
        return Map.of("photoPath", profile.photoPath);
    }

    public record PhotoUploadRequest(
            @NotBlank @Size(max = 7_000_000) String data,
            @NotBlank @Pattern(regexp = "image/(jpeg|png|webp)") String contentType) {
    }

    @GET
    @Path("/favorites")
    @RolesAllowed("USER")
    public List<GameDto> favorites() {
        return currentUser.requireUserProfile().favoriteGames.stream().map(Mappers::toDto).toList();
    }

    @PUT
    @Path("/favorites")
    @RolesAllowed("USER")
    @Transactional
    public List<GameDto> setFavorites(@Valid GameIdsRequest body) {
        UserProfile profile = currentUser.requireUserProfile();
        List<Game> games = body.gameIds() == null
                ? List.of()
                : gameRepository.list("id in ?1", body.gameIds());
        if (body.gameIds() != null && games.size() != body.gameIds().size()) {
            throw new BadRequestException("Uno o più giochi non esistono");
        }
        profile.favoriteGames = new HashSet<>(games);
        userProfileRepository.persist(profile);
        return games.stream().map(Mappers::toDto).toList();
    }

    @GET
    @Path("/signups")
    @RolesAllowed("USER")
    public List<SignupDto> mySignups() {
        return eventSignupRepository
                .find("user.id = ?1 order by event.dateTime asc", currentUser.accountId())
                .list()
                .stream()
                .map(MeResource::toSignupDto)
                .toList();
    }

    @GET
    @Path("/host/events")
    @RolesAllowed({"HOST", "ADMIN"})
    public List<EventDto> myEvents() {
        List<Event> events = eventRepository.list("host.id = ?1 order by dateTime asc", currentUser.accountId());
        Map<Long, Long> counts = eventSignupRepository
                .countsByEventId(events.stream().map(event -> event.id).toList());
        HostProfile host = currentUser.hostProfile();
        String city = host != null ? host.city : "";
        String address = host != null ? host.address : "";
        return events.stream()
                .map(event -> Mappers.toDto(event, counts.getOrDefault(event.id, 0L), city, address))
                .toList();
    }

    static SignupDto toSignupDto(EventSignup signup) {
        HostProfile host = HostProfile.findByAccountId(signup.event.host.id);
        return new SignupDto(
                signup.event.id,
                signup.event.title,
                signup.event.dateTime,
                signup.event.storeName,
                host != null ? host.city : "",
                signup.priceAtSignup);
    }
}

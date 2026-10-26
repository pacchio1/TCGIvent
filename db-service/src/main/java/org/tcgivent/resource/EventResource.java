package org.tcgivent.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.tcgivent.dto.AttendeeDto;
import org.tcgivent.dto.EventDto;
import org.tcgivent.dto.EventRequest;
import org.tcgivent.dto.Mappers;
import org.tcgivent.model.Account;
import org.tcgivent.model.Event;
import org.tcgivent.model.EventSignup;
import org.tcgivent.model.Game;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.EventRepository;
import org.tcgivent.repository.EventSignupRepository;
import org.tcgivent.repository.GameRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;
import org.tcgivent.service.CurrentUserService;
import org.tcgivent.service.PhotoService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("/api/events")
@PermitAll
@Produces(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject
    EventRepository eventRepository;

    @Inject
    EventSignupRepository eventSignupRepository;

    @Inject
    GameRepository gameRepository;

    @Inject
    UserProfileRepository userProfileRepository;

    @Inject
    HostProfileRepository hostProfileRepository;

    @Inject
    CurrentUserService currentUser;

    @Inject
    PhotoService photoService;

    @GET
    public List<EventDto> list(@QueryParam("city") String city, @QueryParam("gameId") Long gameId) {
        List<Long> hostIds = null;
        if (city != null && !city.isBlank()) {
            hostIds = hostProfileRepository.list("lower(city) = lower(?1)", city).stream()
                    .map(profile -> profile.account.id)
                    .toList();
            if (hostIds.isEmpty()) {
                return List.of();
            }
        }
        List<Event> events;
        if (hostIds != null && gameId != null) {
            events = eventRepository.list("host.id in ?1 and game.id = ?2 order by dateTime asc",
                    hostIds, gameId);
        } else if (hostIds != null) {
            events = eventRepository.list("host.id in ?1 order by dateTime asc", hostIds);
        } else if (gameId != null) {
            events = eventRepository.list("game.id = ?1 order by dateTime asc", gameId);
        } else {
            events = eventRepository.list("order by dateTime asc");
        }
        return toDtos(events);
    }

    @GET
    @Path("/{id}")
    public EventDto get(@PathParam("id") Long id) {
        Event event = requireEvent(id);
        return toDto(event, eventSignupRepository.count("event.id", id));
    }

    @POST
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public Response create(@Valid EventRequest req) {
        Account host = currentUser.account();
        var hostProfile = currentUser.requireHostProfile();

        Event event = new Event();
        event.host = host;
        event.storeName = hostProfile.storeName;
        event.title = req.title();
        event.description = req.description();
        event.dateTime = req.dateTime();
        event.price = req.price();
        event.maxParticipants = req.maxParticipants();
        event.game = req.gameId() == null ? null : requireGame(req.gameId());
        event.createdAt = Instant.now();
        eventRepository.persist(event);
        return Response.status(Response.Status.CREATED)
                .entity(Mappers.toDto(event, 0, hostProfile.city, hostProfile.address))
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public EventDto update(@PathParam("id") Long id, @Valid EventRequest req) {
        Event event = requireOwnedEvent(id);
        event.title = req.title();
        event.description = req.description();
        event.dateTime = req.dateTime();
        event.price = req.price();
        event.maxParticipants = req.maxParticipants();
        event.game = req.gameId() == null ? null : requireGame(req.gameId());
        eventRepository.persist(event);
        return toDto(event, eventSignupRepository.count("event.id", id));
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        Event event = requireOwnedEvent(id);
        eventRepository.delete(event);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/photo")
    @RolesAllowed({"HOST", "ADMIN"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public EventDto uploadPhoto(@PathParam("id") Long id, @Valid PhotoUploadRequest req) throws IOException {
        Event event = requireOwnedEvent(id);
        event.photoPath = photoService.saveBase64("event", req.data(), req.contentType());
        eventRepository.persist(event);
        return toDto(event, eventSignupRepository.count("event.id", id));
    }

    public record PhotoUploadRequest(
            @NotBlank @Size(max = 7_000_000) String data,
            @NotBlank @Pattern(regexp = "image/(jpeg|png|webp)") String contentType) {
    }

    @POST
    @Path("/{id}/signup")
    @RolesAllowed("USER")
    @Transactional
    public Response signup(@PathParam("id") Long id) {
        currentUser.requireUserProfile();
        Event event = requireEventForUpdate(id);
        if (!event.dateTime.isAfter(LocalDateTime.now(java.time.ZoneId.of("UTC")))) {
            throw new BadRequestException("L'evento è già passato");
        }
        if (eventSignupRepository.existsByEventAndUser(event, currentUser.accountId())) {
            throw new BadRequestException("Sei già prenotato a questo evento");
        }
        long attendees = eventSignupRepository.count("event.id", id);
        if (attendees >= event.maxParticipants) {
            throw new BadRequestException("Evento sold out");
        }
        EventSignup signup = new EventSignup();
        signup.event = event;
        signup.user = currentUser.account();
        signup.priceAtSignup = event.price == null ? BigDecimal.ZERO : event.price;
        signup.createdAt = Instant.now();
        eventSignupRepository.persist(signup);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}/signup")
    @RolesAllowed("USER")
    @Transactional
    public Response unsignup(@PathParam("id") Long id) {
        Event event = requireEvent(id);
        EventSignup signup = eventSignupRepository
                .find("event.id = ?1 and user.id = ?2", id, currentUser.accountId())
                .firstResult();
        if (signup == null) {
            throw new NotFoundException();
        }
        eventSignupRepository.delete(signup);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/attendees")
    @RolesAllowed({"HOST", "ADMIN"})
    public List<AttendeeDto> attendees(@PathParam("id") Long id) {
        requireOwnedEvent(id);
        List<EventSignup> signups = eventSignupRepository
                .find("event.id = ?1 order by createdAt asc", id).list();
        Map<Long, UserProfile> profiles = new java.util.HashMap<>();
        List<AttendeeDto> result = new ArrayList<>();
        for (EventSignup signup : signups) {
            Long accountId = signup.user.id;
            UserProfile profile = profiles.computeIfAbsent(accountId, aid -> {
                return UserProfile.findByAccountId(aid);
            });
            result.add(new AttendeeDto(accountId,
                    profile != null ? profile.username : "utente #" + accountId,
                    profile != null ? profile.firstName : null,
                    profile != null ? profile.lastName : null,
                    signup.createdAt));
        }
        return result;
    }

    private Event requireEvent(Long id) {
        Event event = eventRepository.findById(id);
        if (event == null) {
            throw new NotFoundException();
        }
        return event;
    }

    private Event requireEventForUpdate(Long id) {
        Event event = eventRepository.findById(id, LockModeType.PESSIMISTIC_WRITE);
        if (event == null) {
            throw new NotFoundException();
        }
        return event;
    }

    private Event requireOwnedEvent(Long id) {
        if (currentUser.isAdmin()) {
            return requireEvent(id);
        }
        Event event = requireEvent(id);
        if (!event.host.id.equals(currentUser.accountId())) {
            throw new NotFoundException();
        }
        return event;
    }

    private Game requireGame(Long gameId) {
        Game game = gameRepository.findById(gameId);
        if (game == null) {
            throw new BadRequestException("Gioco non trovato");
        }
        return game;
    }

    private EventDto toDto(Event event, long attendeesCount) {
        HostProfile profile = HostProfile.findByAccountId(event.host.id);
        return Mappers.toDto(event, attendeesCount,
                profile != null ? profile.city : "",
                profile != null ? profile.address : "");
    }

    private List<EventDto> toDtos(List<Event> events) {
        Map<Long, Long> counts = eventSignupRepository
                .countsByEventId(events.stream().map(e -> e.id).toList());
        Map<Long, HostProfile> profiles = storeProfiles(events);
        List<EventDto> dtos = new ArrayList<>(events.size());
        for (Event event : events) {
            HostProfile profile = profiles.get(event.host.id);
            dtos.add(Mappers.toDto(event, counts.getOrDefault(event.id, 0L),
                    profile != null ? profile.city : "",
                    profile != null ? profile.address : ""));
        }
        return dtos;
    }

    private Map<Long, HostProfile> storeProfiles(List<Event> events) {
        List<Long> hostIds = events.stream().map(event -> event.host.id).distinct().toList();
        if (hostIds.isEmpty()) {
            return Map.of();
        }
        return hostProfileRepository.list("account.id in ?1", hostIds).stream()
                .collect(java.util.stream.Collectors.toMap(
                        profile -> profile.account.id, profile -> profile));
    }
}

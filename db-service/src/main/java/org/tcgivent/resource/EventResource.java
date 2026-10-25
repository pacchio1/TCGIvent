package org.tcgivent.resource;

import org.jboss.resteasy.reactive.multipart.FileUpload;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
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
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.EventRepository;
import org.tcgivent.repository.EventSignupRepository;
import org.tcgivent.repository.GameRepository;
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
    CurrentUserService currentUser;

    @Inject
    PhotoService photoService;

    @GET
    public List<EventDto> list(@QueryParam("city") String city, @QueryParam("gameId") Long gameId) {
        List<Event> events;
        if (city != null && !city.isBlank() && gameId != null) {
            events = eventRepository.list("lower(city) = lower(?1) and game.id = ?2 order by dateTime asc",
                    city, gameId);
        } else if (city != null && !city.isBlank()) {
            events = eventRepository.list("lower(city) = lower(?1) order by dateTime asc", city);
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
        return Mappers.toDto(event, eventSignupRepository.count("event.id", id));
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
        event.city = req.city();
        event.address = req.address();
        event.price = req.price();
        event.maxParticipants = req.maxParticipants();
        event.game = req.gameId() == null ? null : requireGame(req.gameId());
        event.createdAt = Instant.now();
        eventRepository.persist(event);
        return Response.status(Response.Status.CREATED)
                .entity(Mappers.toDto(event, 0))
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
        event.city = req.city();
        event.address = req.address();
        event.price = req.price();
        event.maxParticipants = req.maxParticipants();
        event.game = req.gameId() == null ? null : requireGame(req.gameId());
        eventRepository.persist(event);
        return Mappers.toDto(event, eventSignupRepository.count("event.id", id));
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
    public EventDto uploadPhoto(@PathParam("id") Long id, PhotoUploadRequest req) throws IOException {
        Event event = requireOwnedEvent(id);
        byte[] data = java.util.Base64.getDecoder().decode(req.data());
        event.photoPath = photoService.saveBytes("event", data, req.contentType());
        eventRepository.persist(event);
        return Mappers.toDto(event, eventSignupRepository.count("event.id", id));
    }

    public record PhotoUploadRequest(String data, String contentType) {}

    @POST
    @Path("/{id}/signup")
    @RolesAllowed("USER")
    @Transactional
    public Response signup(@PathParam("id") Long id) {
        UserProfile profile = currentUser.requireUserProfile();
        Event event = requireEvent(id);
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

    private List<EventDto> toDtos(List<Event> events) {
        Map<Long, Long> counts = eventSignupRepository
                .countsByEventId(events.stream().map(e -> e.id).toList());
        List<EventDto> dtos = new ArrayList<>(events.size());
        for (Event event : events) {
            dtos.add(Mappers.toDto(event, counts.getOrDefault(event.id, 0L)));
        }
        return dtos;
    }
}

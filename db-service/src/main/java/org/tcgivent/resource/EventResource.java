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
import org.tcgivent.dto.TournamentMatchDto;
import org.tcgivent.dto.EventRequest;
import org.tcgivent.dto.Mappers;
import org.tcgivent.model.Account;
import org.tcgivent.model.Event;
import org.tcgivent.model.EventSignup;
import org.tcgivent.model.TournamentMatch;
import org.tcgivent.model.Game;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.EventRepository;
import org.tcgivent.repository.EventSignupRepository;
import org.tcgivent.repository.TournamentMatchRepository;
import org.tcgivent.repository.GameRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;
import org.tcgivent.service.CurrentUserService;
import org.tcgivent.service.PhotoService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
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
    TournamentMatchRepository tournamentMatchRepository;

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
        LocalDateTime cutoff = visibleCutoff();
        events = events.stream().filter(e -> !e.dateTime.isBefore(cutoff)).toList();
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
    public Response signup(@PathParam("id") Long id, @Valid SignupRequest req) {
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
        signup.playerId = req.playerId().trim();
        signup.createdAt = Instant.now();
        eventSignupRepository.persist(signup);
        return Response.noContent().build();
    }

    public record SignupRequest(@NotBlank @Size(max = 100) String playerId) {}

    @DELETE
    @Path("/{id}/signup")
    @RolesAllowed("USER")
    @Transactional
    public Response unsignup(@PathParam("id") Long id) {
        Event event = requireEvent(id);
        if (tournamentMatchRepository.count("event.id", id) > 0) {
            throw new BadRequestException("Torneo già generato: impossibile disiscriversi");
        }
        EventSignup signup = eventSignupRepository
                .find("event.id = ?1 and user.id = ?2", id, currentUser.accountId())
                .firstResult();
        if (signup == null) {
            throw new NotFoundException();
        }
        eventSignupRepository.delete(signup);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}/signup/{accountId}")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public Response kick(@PathParam("id") Long id, @PathParam("accountId") Long accountId) {
        requireOwnedEvent(id);
        if (tournamentMatchRepository.count("event.id", id) > 0) {
            throw new BadRequestException("Torneo già generato: impossibile rimuovere iscritti");
        }
        EventSignup signup = eventSignupRepository
                .find("event.id = ?1 and user.id = ?2", id, accountId).firstResult();
        if (signup == null) throw new NotFoundException();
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
                    profile != null ? profile.birthDate : null,
                    signup.playerId,
                    signup.createdAt));
        }
        return result;
    }

    @GET
    @Path("/{id}/tournament")
    public List<TournamentMatchDto> tournament(@PathParam("id") Long id) {
        requireEvent(id);
        List<TournamentMatch> matches = tournamentMatchRepository.list("event.id = ?1 order by bracket, round, position", id);
        // resolve names
        java.util.Map<Long, String> names = new java.util.HashMap<>();
        List<TournamentMatchDto> result = new ArrayList<>();
        for (TournamentMatch m : matches) {
            result.add(new TournamentMatchDto(m.id, m.round, m.bracket, m.position,
                    m.p1AccountId, nameOf(m.p1AccountId, names),
                    m.p2AccountId, nameOf(m.p2AccountId, names),
                    m.result, m.winnerAccountId));
        }
        return result;
    }

    @POST
    @Path("/{id}/tournament/generate")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public Response generateTournament(@PathParam("id") Long id) {
        Event event = requireOwnedEvent(id);
        // delete existing
        tournamentMatchRepository.delete("event.id", id);
        // attendees
        List<EventSignup> signups = eventSignupRepository.find("event.id = ?1 order by createdAt asc", id).list();
        List<Long> participants = signups.stream().map(s -> s.user.id).toList();
        if (participants.size() < 2) {
            throw new BadRequestException("Servono almeno 2 iscritti");
        }
        generateBracket(event, participants);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}/tournament/matches/{matchId}")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public TournamentMatchDto updateMatchResult(@PathParam("id") Long id, @PathParam("matchId") Long matchId, MatchResultRequest req) {
        requireOwnedEvent(id);
        TournamentMatch m = tournamentMatchRepository.findById(matchId);
        if (m == null || !m.event.id.equals(id)) throw new NotFoundException();
        String r = req.result();
        if (r == null || !(r.equals("WIN_P1") || r.equals("WIN_P2") || r.equals("DRAW") || r.equals("DOUBLE_LOSS"))) {
            throw new BadRequestException("Risultato non valido");
        }
        m.result = r;
        if (r.equals("WIN_P1")) m.winnerAccountId = m.p1AccountId;
        else if (r.equals("WIN_P2")) m.winnerAccountId = m.p2AccountId;
        else m.winnerAccountId = null;
        tournamentMatchRepository.persist(m);
        applyResult(m);
        // reload
        TournamentMatch fresh = tournamentMatchRepository.findById(matchId);
        java.util.Map<Long, String> names = new java.util.HashMap<>();
        return new TournamentMatchDto(fresh.id, fresh.round, fresh.bracket, fresh.position,
                fresh.p1AccountId, nameOf(fresh.p1AccountId, names),
                fresh.p2AccountId, nameOf(fresh.p2AccountId, names),
                fresh.result, fresh.winnerAccountId);
    }

    @DELETE
    @Path("/{id}/tournament")
    @RolesAllowed({"HOST", "ADMIN"})
    @Transactional
    public Response deleteTournament(@PathParam("id") Long id) {
        requireOwnedEvent(id);
        tournamentMatchRepository.delete("event.id", id);
        return Response.noContent().build();
    }

    public record MatchResultRequest(String result) {}

    private String nameOf(Long accountId, java.util.Map<Long, String> cache) {
        if (accountId == null) return null;
        return cache.computeIfAbsent(accountId, aid -> {
            org.tcgivent.model.UserProfile p = org.tcgivent.model.UserProfile.findByAccountId(aid);
            if (p != null) return p.username;
            org.tcgivent.model.HostProfile h = org.tcgivent.model.HostProfile.findByAccountId(aid);
            if (h != null) return h.storeName;
            return "utente #" + aid;
        });
    }

    private void applyResult(TournamentMatch m) {
        Long winner = m.winnerAccountId;
        Long loser = null;
        if (m.result != null && m.result.equals("WIN_P1")) loser = m.p2AccountId;
        else if (m.result != null && m.result.equals("WIN_P2")) loser = m.p1AccountId;

        if (m.nextWinMatchId != null && winner != null) {
            TournamentMatch next = tournamentMatchRepository.findById(m.nextWinMatchId);
            if (next != null) {
                if (m.nextWinSlot == 1) next.p1AccountId = winner; else next.p2AccountId = winner;
                tournamentMatchRepository.persist(next);
            }
        }
        if (m.nextLoseMatchId != null && loser != null) {
            TournamentMatch next = tournamentMatchRepository.findById(m.nextLoseMatchId);
            if (next != null) {
                if (m.nextLoseSlot == 1) next.p1AccountId = loser; else next.p2AccountId = loser;
                tournamentMatchRepository.persist(next);
            }
        }
        // bye auto-advance if only one participant
    }

    private void generateBracket(Event event, List<Long> participants) {
        int n = participants.size();
        int size = 1;
        while (size < n) size <<= 1;
        if (size < 2) size = 2;
        // pad
        List<Long> seeds = new ArrayList<>(participants);
        while (seeds.size() < size) seeds.add(null);

        int rounds = Integer.numberOfTrailingZeros(size); // log2

        // create WB matches
        // wbMatches[r][i]
        TournamentMatch[][] wb = new TournamentMatch[rounds][];
        for (int r = 0; r < rounds; r++) {
            int count = 1 << (rounds - r - 1);
            wb[r] = new TournamentMatch[count];
            for (int i = 0; i < count; i++) {
                TournamentMatch m = new TournamentMatch();
                m.event = event;
                m.bracket = "WINNERS";
                m.round = r + 1;
                m.position = i;
                m.createdAt = java.time.Instant.now();
                if (r == 0) {
                    m.p1AccountId = seeds.get(2 * i);
                    m.p2AccountId = seeds.get(2 * i + 1);
                }
                tournamentMatchRepository.persist(m);
                wb[r][i] = m;
            }
        }
        // links WB
        for (int r = 0; r < rounds - 1; r++) {
            for (int i = 0; i < wb[r].length; i++) {
                TournamentMatch m = wb[r][i];
                int parent = i / 2;
                m.nextWinMatchId = wb[r + 1][parent].id;
                m.nextWinSlot = (i % 2 == 0) ? 1 : 2;
                tournamentMatchRepository.persist(m);
            }
        }

        // LB
        java.util.List<java.util.List<TournamentMatch>> lbRounds = new java.util.ArrayList<>();
        // round0: pair WB R1 losers
        int lb0Count = wb[0].length / 2;
        if (lb0Count < 1) lb0Count = 1;
        java.util.List<TournamentMatch> lbRound = new java.util.ArrayList<>();
        for (int j = 0; j < lb0Count; j++) {
            TournamentMatch m = new TournamentMatch();
            m.event = event;
            m.bracket = "LOSERS";
            m.round = 1;
            m.position = j;
            m.createdAt = java.time.Instant.now();
            tournamentMatchRepository.persist(m);
            // link losers from wb[0][2j], wb[0][2j+1]
            if (2 * j < wb[0].length) {
                wb[0][2 * j].nextLoseMatchId = m.id;
                wb[0][2 * j].nextLoseSlot = 1;
                tournamentMatchRepository.persist(wb[0][2 * j]);
            }
            if (2 * j + 1 < wb[0].length) {
                wb[0][2 * j + 1].nextLoseMatchId = m.id;
                wb[0][2 * j + 1].nextLoseSlot = 2;
                tournamentMatchRepository.persist(wb[0][2 * j + 1]);
            }
            lbRound.add(m);
        }
        lbRounds.add(lbRound);

        int currentLbRoundNum = 2;
        for (int wbRound = 1; wbRound <= rounds - 2; wbRound++) {
            int losersCount = 1 << (rounds - wbRound - 1);
            // inject round
            java.util.List<TournamentMatch> injectRound = new java.util.ArrayList<>();
            for (int i = 0; i < losersCount; i++) {
                TournamentMatch m = new TournamentMatch();
                m.event = event;
                m.bracket = "LOSERS";
                m.round = currentLbRoundNum;
                m.position = i;
                m.createdAt = java.time.Instant.now();
                tournamentMatchRepository.persist(m);
                // link previous lb winner
                java.util.List<TournamentMatch> prev = lbRounds.get(lbRounds.size() - 1);
                if (i < prev.size()) {
                    prev.get(i).nextWinMatchId = m.id;
                    prev.get(i).nextWinSlot = 1;
                    tournamentMatchRepository.persist(prev.get(i));
                }
                // link wb loser
                if (i < wb[wbRound].length) {
                    wb[wbRound][i].nextLoseMatchId = m.id;
                    wb[wbRound][i].nextLoseSlot = 2;
                    tournamentMatchRepository.persist(wb[wbRound][i]);
                }
                injectRound.add(m);
            }
            lbRounds.add(injectRound);
            currentLbRoundNum++;
            // pair round if more wb rounds remain
            if (wbRound < rounds - 2) {
                int pairCount = losersCount / 2;
                if (pairCount < 1) pairCount = 1;
                java.util.List<TournamentMatch> pairRound = new java.util.ArrayList<>();
                for (int j = 0; j < pairCount; j++) {
                    TournamentMatch m = new TournamentMatch();
                    m.event = event;
                    m.bracket = "LOSERS";
                    m.round = currentLbRoundNum;
                    m.position = j;
                    m.createdAt = java.time.Instant.now();
                    tournamentMatchRepository.persist(m);
                    java.util.List<TournamentMatch> prev = lbRounds.get(lbRounds.size() - 1);
                    if (2 * j < prev.size()) {
                        prev.get(2 * j).nextWinMatchId = m.id;
                        prev.get(2 * j).nextWinSlot = 1;
                        tournamentMatchRepository.persist(prev.get(2 * j));
                    }
                    if (2 * j + 1 < prev.size()) {
                        prev.get(2 * j + 1).nextWinMatchId = m.id;
                        prev.get(2 * j + 1).nextWinSlot = 2;
                        tournamentMatchRepository.persist(prev.get(2 * j + 1));
                    }
                    pairRound.add(m);
                }
                lbRounds.add(pairRound);
                currentLbRoundNum++;
            }
        }
        // reduce to single
        while (lbRounds.get(lbRounds.size() - 1).size() > 1) {
            java.util.List<TournamentMatch> prev = lbRounds.get(lbRounds.size() - 1);
            int pc = prev.size() / 2;
            if (pc < 1) pc = 1;
            java.util.List<TournamentMatch> nr = new java.util.ArrayList<>();
            for (int j = 0; j < pc; j++) {
                TournamentMatch m = new TournamentMatch();
                m.event = event;
                m.bracket = "LOSERS";
                m.round = currentLbRoundNum;
                m.position = j;
                m.createdAt = java.time.Instant.now();
                tournamentMatchRepository.persist(m);
                if (2 * j < prev.size()) {
                    prev.get(2 * j).nextWinMatchId = m.id;
                    prev.get(2 * j).nextWinSlot = 1;
                    tournamentMatchRepository.persist(prev.get(2 * j));
                }
                if (2 * j + 1 < prev.size()) {
                    prev.get(2 * j + 1).nextWinMatchId = m.id;
                    prev.get(2 * j + 1).nextWinSlot = 2;
                    tournamentMatchRepository.persist(prev.get(2 * j + 1));
                }
                nr.add(m);
            }
            lbRounds.add(nr);
            currentLbRoundNum++;
        }

        // Grand final
        TournamentMatch gf = new TournamentMatch();
        gf.event = event;
        gf.bracket = "GRAND_FINAL";
        gf.round = 1;
        gf.position = 0;
        gf.createdAt = java.time.Instant.now();
        tournamentMatchRepository.persist(gf);
        // WB final winner -> slot1
        TournamentMatch wbFinal = wb[rounds - 1][0];
        wbFinal.nextWinMatchId = gf.id;
        wbFinal.nextWinSlot = 1;
        tournamentMatchRepository.persist(wbFinal);
        // LB final winner -> slot2
        java.util.List<TournamentMatch> lbFinal = lbRounds.get(lbRounds.size() - 1);
        if (!lbFinal.isEmpty()) {
            TournamentMatch lbf = lbFinal.get(0);
            lbf.nextWinMatchId = gf.id;
            lbf.nextWinSlot = 2;
            tournamentMatchRepository.persist(lbf);
        }

        // bye auto-advance for WB R1
        for (TournamentMatch m : wb[0]) {
            if (m.p1AccountId == null && m.p2AccountId == null) continue;
            if (m.p1AccountId == null) {
                m.result = "WIN_P2";
                m.winnerAccountId = m.p2AccountId;
                tournamentMatchRepository.persist(m);
                applyResult(m);
            } else if (m.p2AccountId == null) {
                m.result = "WIN_P1";
                m.winnerAccountId = m.p1AccountId;
                tournamentMatchRepository.persist(m);
                applyResult(m);
            }
        }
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

    private LocalDateTime visibleCutoff() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDateTime oneAmToday = today.atTime(1, 0);
        if (LocalDateTime.now(ZoneOffset.UTC).isBefore(oneAmToday)) {
            return today.minusDays(1).atTime(1, 0);
        }
        return oneAmToday;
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

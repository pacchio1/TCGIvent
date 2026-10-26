package org.tcgivent.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.tcgivent.dto.GameDto;
import org.tcgivent.dto.Mappers;
import org.tcgivent.model.Game;
import org.tcgivent.repository.GameRepository;

import java.util.List;

@Path("/api/games")
@PermitAll
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {

    @Inject
    GameRepository gameRepository;

    @GET
    public List<GameDto> list() {
        return gameRepository.streamAll()
                .sorted((a, b) -> a.name.compareToIgnoreCase(b.name))
                .map(Mappers::toDto)
                .toList();
    }

    @POST
    @RolesAllowed("ADMIN")
    @Transactional
    public Response create(@Valid GameRequest req) {
        if (gameRepository.find("name", req.name()).firstResult() != null) {
            throw new BadRequestException("Gioco già esistente");
        }
        Game game = new Game();
        game.name = req.name().trim();
        gameRepository.persist(game);
        return Response.status(Response.Status.CREATED)
                .entity(Mappers.toDto(game))
                .build();
    }

    public record GameRequest(@NotBlank @Size(max = 100) String name) {}
}

package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.Game;

@ApplicationScoped
public class GameRepository implements PanacheRepository<Game> {
}

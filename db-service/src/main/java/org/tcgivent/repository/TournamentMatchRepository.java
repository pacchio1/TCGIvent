package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.TournamentMatch;

@ApplicationScoped
public class TournamentMatchRepository implements PanacheRepository<TournamentMatch> {
}

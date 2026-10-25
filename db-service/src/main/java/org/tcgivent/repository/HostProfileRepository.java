package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.HostProfile;

@ApplicationScoped
public class HostProfileRepository implements PanacheRepository<HostProfile> {
}

package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.UserProfile;

@ApplicationScoped
public class UserProfileRepository implements PanacheRepository<UserProfile> {
}

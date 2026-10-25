package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "login_rate_limit_mutex")
public class LoginRateLimitMutex extends PanacheEntityBase {

    @Id
    public Long id;
}

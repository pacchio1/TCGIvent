package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "event_signup",
        uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "user_account_id"}))
public class EventSignup extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    public Event event;

    @ManyToOne
    @JoinColumn(name = "user_account_id", nullable = false)
    public Account user;

    @Column(name = "price_at_signup", nullable = false)
    public BigDecimal priceAtSignup;

    @Column(name = "player_id")
    public String playerId;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;
}

package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "host_account_id", nullable = false)
    public Account host;

    @Column(name = "store_name", nullable = false)
    public String storeName;

    @ManyToOne
    @JoinColumn(name = "game_id")
    public Game game;

    @Column(name = "title", nullable = false)
    public String title;

    @Column(name = "description", columnDefinition = "text")
    public String description;

    @Column(name = "date_time", nullable = false)
    public LocalDateTime dateTime;

    @Column(name = "city", nullable = false)
    public String city;

    @Column(name = "address", nullable = false)
    public String address;

    @Column(name = "price", nullable = false)
    public BigDecimal price;

    @Column(name = "max_participants", nullable = false)
    public Integer maxParticipants;

    @Column(name = "photo_path")
    public String photoPath;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;
}

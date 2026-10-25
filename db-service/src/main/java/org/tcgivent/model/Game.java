package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "game")
public class Game extends PanacheEntity {

    @Column(name = "name", nullable = false, unique = true)
    public String name;
}

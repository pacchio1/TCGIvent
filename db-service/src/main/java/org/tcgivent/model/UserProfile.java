package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_profile")
public class UserProfile extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    public Account account;

    @Column(name = "username", nullable = false, unique = true)
    public String username;

    @Column(name = "first_name")
    public String firstName;

    @Column(name = "last_name")
    public String lastName;

    @Column(name = "birth_date")
    public java.time.LocalDate birthDate;

    @Column(name = "player_id")
    public String playerId;

    @Column(name = "city")
    public String city;

    @Column(name = "photo_path")
    public String photoPath;

    @ManyToMany
    @JoinTable(
            name = "user_favorite",
            joinColumns = @JoinColumn(name = "user_profile_id"),
            inverseJoinColumns = @JoinColumn(name = "game_id"))
    public Set<Game> favoriteGames = new HashSet<>();

    public static UserProfile findByAccountId(Long accountId) {
        return find("account.id", accountId).firstResult();
    }

    public static boolean existsUsername(String username) {
        return count("username", username) > 0;
    }
}

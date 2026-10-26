package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tournament_match")
public class TournamentMatch extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    public Event event;

    @Column(name = "round", nullable = false)
    public int round;

    @Column(name = "bracket", nullable = false)
    public String bracket;

    @Column(name = "position", nullable = false)
    public int position;

    @Column(name = "p1_account_id")
    public Long p1AccountId;

    @Column(name = "p2_account_id")
    public Long p2AccountId;

    @Column(name = "result")
    public String result;

    @Column(name = "winner_account_id")
    public Long winnerAccountId;

    @Column(name = "next_win_match_id")
    public Long nextWinMatchId;

    @Column(name = "next_win_slot")
    public Integer nextWinSlot;

    @Column(name = "next_lose_match_id")
    public Long nextLoseMatchId;

    @Column(name = "next_lose_slot")
    public Integer nextLoseSlot;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;
}

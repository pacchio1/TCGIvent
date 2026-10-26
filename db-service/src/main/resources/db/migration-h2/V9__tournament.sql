CREATE SEQUENCE tournament_match_seq INCREMENT BY 50 START 1000;
CREATE TABLE tournament_match (
    id BIGINT DEFAULT nextval('tournament_match_seq') PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    round INT NOT NULL,
    bracket VARCHAR(20) NOT NULL CHECK (bracket IN ('WINNERS','LOSERS','GRAND_FINAL')),
    position INT NOT NULL,
    p1_account_id BIGINT REFERENCES account (id) ON DELETE SET NULL,
    p2_account_id BIGINT REFERENCES account (id) ON DELETE SET NULL,
    result VARCHAR(20) CHECK (result IN ('WIN_P1','WIN_P2','DRAW','DOUBLE_LOSS')),
    winner_account_id BIGINT REFERENCES account (id) ON DELETE SET NULL,
    next_win_match_id BIGINT REFERENCES tournament_match (id) ON DELETE SET NULL,
    next_win_slot INT,
    next_lose_match_id BIGINT REFERENCES tournament_match (id) ON DELETE SET NULL,
    next_lose_slot INT,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_tournament_match_event ON tournament_match (event_id);

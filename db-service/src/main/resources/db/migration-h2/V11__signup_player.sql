ALTER TABLE event_signup ADD COLUMN player_id VARCHAR(100);

UPDATE event_signup SET player_id = 'PID-' || user_account_id WHERE player_id IS NULL;

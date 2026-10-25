CREATE SEQUENCE account_seq INCREMENT BY 50 START 1000;
CREATE TABLE account (
    id BIGINT DEFAULT nextval('account_seq') PRIMARY KEY,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('USER', 'HOST', 'ADMIN')),
    banned BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE SEQUENCE user_profile_seq INCREMENT BY 50 START 1000;
CREATE TABLE user_profile (
    id BIGINT DEFAULT nextval('user_profile_seq') PRIMARY KEY,
    account_id BIGINT NOT NULL UNIQUE REFERENCES account (id) ON DELETE CASCADE,
    username TEXT NOT NULL UNIQUE,
    city TEXT,
    photo_path TEXT
);

CREATE SEQUENCE host_profile_seq INCREMENT BY 50 START 1000;
CREATE TABLE host_profile (
    id BIGINT DEFAULT nextval('host_profile_seq') PRIMARY KEY,
    account_id BIGINT NOT NULL UNIQUE REFERENCES account (id) ON DELETE CASCADE,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    birth_date DATE NOT NULL,
    store_name TEXT NOT NULL,
    city TEXT NOT NULL,
    address TEXT NOT NULL,
    tax_code TEXT NOT NULL,
    phone TEXT NOT NULL
);

CREATE SEQUENCE game_seq INCREMENT BY 50 START 1000;
CREATE TABLE game (
    id BIGINT DEFAULT nextval('game_seq') PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE user_favorite (
    user_profile_id BIGINT NOT NULL REFERENCES user_profile (id) ON DELETE CASCADE,
    game_id BIGINT NOT NULL REFERENCES game (id) ON DELETE CASCADE,
    PRIMARY KEY (user_profile_id, game_id)
);

CREATE SEQUENCE events_seq INCREMENT BY 50 START 1000;
CREATE TABLE events (
    id BIGINT DEFAULT nextval('events_seq') PRIMARY KEY,
    host_account_id BIGINT NOT NULL REFERENCES account (id) ON DELETE CASCADE,
    game_id BIGINT REFERENCES game (id) ON DELETE SET NULL,
    store_name TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    date_time TIMESTAMP NOT NULL,
    city TEXT NOT NULL,
    address TEXT NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    max_participants INT NOT NULL,
    photo_path TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_events_city ON events (city);
CREATE INDEX idx_events_date ON events (date_time);

CREATE SEQUENCE event_signup_seq INCREMENT BY 50 START 1000;
CREATE TABLE event_signup (
    id BIGINT DEFAULT nextval('event_signup_seq') PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    user_account_id BIGINT NOT NULL REFERENCES account (id) ON DELETE CASCADE,
    price_at_signup NUMERIC(10, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    UNIQUE (event_id, user_account_id)
);

INSERT INTO game (name) VALUES
    ('Magic: The Gathering'),
    ('Pokémon TCG'),
    ('Yu-Gi-Oh!'),
    ('One Piece Card Game'),
    ('Lorcana'),
    ('Flesh and Blood'),
    ('Digimon Card Game'),
    ('Star Wars Unlimited'),
    ('KeyForge'),
    ('Vanguard');

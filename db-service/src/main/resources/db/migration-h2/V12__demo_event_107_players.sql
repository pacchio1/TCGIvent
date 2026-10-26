-- Extra demo players make the seeded Pokémon event useful for bracket previews.
INSERT INTO account (id, email, password_hash, role, banned, created_at) VALUES
    (24, 'player24@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (25, 'player25@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (26, 'player26@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (27, 'player27@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (28, 'player28@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (29, 'player29@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (30, 'player30@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (31, 'player31@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (32, 'player32@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (33, 'player33@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (34, 'player34@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (35, 'player35@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP),
    (36, 'player36@test.it', '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER', false, CURRENT_TIMESTAMP);

INSERT INTO user_profile (id, account_id, username, city, first_name, last_name) VALUES
    (24, 24, 'charizardEX', 'Milano', 'Luca', 'Ferrari'),
    (25, 25, 'mewtwo_99', 'Milano', 'Sara', 'Romano'),
    (26, 26, 'pikachuPro', 'Milano', 'Paolo', 'Gallo'),
    (27, 27, 'eeveeTrainer', 'Milano', 'Elena', 'Costa'),
    (28, 28, 'snorlaxTCG', 'Milano', 'Davide', 'Fontana'),
    (29, 29, 'gengarNight', 'Milano', 'Chiara', 'Marini'),
    (30, 30, 'dragoniteV', 'Milano', 'Matteo', 'Greco'),
    (31, 31, 'lucarioGX', 'Milano', 'Giulia', 'Conti'),
    (32, 32, 'rapidash', 'Milano', 'Andrea', 'Lombardi'),
    (33, 33, 'mimikyuMask', 'Milano', 'Francesca', 'Moretti'),
    (34, 34, 'blastoiseEX', 'Milano', 'Stefano', 'Barbieri'),
    (35, 35, 'umbreonMoon', 'Milano', 'Valentina', 'Ricci'),
    (36, 36, 'garchompAce', 'Milano', 'Simone', 'Rinaldi');

INSERT INTO event_signup (event_id, user_account_id, price_at_signup, player_id, created_at) VALUES
    (107, 24, 5.00, 'PID-24', DATEADD('SECOND', 1, CURRENT_TIMESTAMP)),
    (107, 25, 5.00, 'PID-25', DATEADD('SECOND', 2, CURRENT_TIMESTAMP)),
    (107, 26, 5.00, 'PID-26', DATEADD('SECOND', 3, CURRENT_TIMESTAMP)),
    (107, 27, 5.00, 'PID-27', DATEADD('SECOND', 4, CURRENT_TIMESTAMP)),
    (107, 28, 5.00, 'PID-28', DATEADD('SECOND', 5, CURRENT_TIMESTAMP)),
    (107, 29, 5.00, 'PID-29', DATEADD('SECOND', 6, CURRENT_TIMESTAMP)),
    (107, 30, 5.00, 'PID-30', DATEADD('SECOND', 7, CURRENT_TIMESTAMP)),
    (107, 31, 5.00, 'PID-31', DATEADD('SECOND', 8, CURRENT_TIMESTAMP)),
    (107, 32, 5.00, 'PID-32', DATEADD('SECOND', 9, CURRENT_TIMESTAMP)),
    (107, 33, 5.00, 'PID-33', DATEADD('SECOND', 10, CURRENT_TIMESTAMP)),
    (107, 34, 5.00, 'PID-34', DATEADD('SECOND', 11, CURRENT_TIMESTAMP)),
    (107, 35, 5.00, 'PID-35', DATEADD('SECOND', 12, CURRENT_TIMESTAMP)),
    (107, 36, 5.00, 'PID-36', DATEADD('SECOND', 13, CURRENT_TIMESTAMP));

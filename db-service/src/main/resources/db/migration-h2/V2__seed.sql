INSERT INTO account (id, email, password_hash, role, banned, created_at) VALUES
    (1,  'admin@tcgivent.it', '$2a$12$3ciQu8PIYeT//ai1uUl.7u0pWdeeBMg26YBrsL0aHErXErHpWNfWe', 'ADMIN', false, CURRENT_TIMESTAMP),
    (11, 'store1@test.it',    '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'HOST',  false, CURRENT_TIMESTAMP),
    (12, 'store2@test.it',    '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'HOST',  false, CURRENT_TIMESTAMP),
    (21, 'mario@test.it',     '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, CURRENT_TIMESTAMP),
    (22, 'luigi@test.it',     '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, CURRENT_TIMESTAMP),
    (23, 'anna@test.it',      '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, CURRENT_TIMESTAMP);

INSERT INTO host_profile (id, account_id, first_name, last_name, birth_date, store_name, city, address, tax_code, phone) VALUES
    (11, 11, 'Giulia', 'Rossi',   DATE '1990-03-14', 'Mondo Gaming', 'Milano', 'Via Fanti 12', 'MRZGXA80B14F205X', '02 5123 4567'),
    (12, 12, 'Marco',  'Bianchi', DATE '1985-07-02', 'Enter Card', 'Napoli', 'Via Toledo 4', 'BNCMRG85L02F839Y', '081 7654 321'),
    (1,  1,  'Admin', 'TCG Ivent', DATE '1990-01-01', 'TCG Ivent HQ', 'Milano', 'Via Roma 1',      'ADMN000000000000', '02 0000 0000');

INSERT INTO user_profile (id, account_id, username, city) VALUES
    (21, 21, 'mario92', 'Roma'),
    (22, 22, 'luigT',   'Torino'),
    (23, 23, 'anna_x',  'Milano');

INSERT INTO user_favorite (user_profile_id, game_id) VALUES
    ((SELECT id FROM user_profile WHERE username = 'mario92'), (SELECT id FROM game WHERE name = 'Pokémon TCG')),
    ((SELECT id FROM user_profile WHERE username = 'mario92'), (SELECT id FROM game WHERE name = 'One Piece Card Game')),
    ((SELECT id FROM user_profile WHERE username = 'luigT'),   (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'));

INSERT INTO events (id, host_account_id, game_id, store_name, title, description, date_time, address, price, max_participants, created_at) VALUES
    (101, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),         'Mondo Gaming', 'Torneo Pokémon Lap 1', 'Formato Lap classico, 3 round.',       DATEADD('DAY', 4, CURRENT_TIMESTAMP), 'Via Fanti 12', 10.00, 16, CURRENT_TIMESTAMP),
    (102, 11, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),'Mondo Gaming', 'Draft Modern',         'Mazzo incluso, premi in promo pack.',  DATEADD('DAY', 7, CURRENT_TIMESTAMP), 'Via Fanti 12', 15.00, 12, CURRENT_TIMESTAMP),
    (103, 11, (SELECT id FROM game WHERE name = 'One Piece Card Game'), 'Mondo Gaming', 'OP07 Torneo',          'Best-of-1, registro opzionale TCG+.',  DATEADD('DAY', 10, CURRENT_TIMESTAMP), 'Via Fanti 12', 12.50, 16, CURRENT_TIMESTAMP),
    (104, 12, (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'),           'Enter Card',   'Q Yu-Gi-Oh!',          'Formato pauper, bye per top 8.',       DATEADD('DAY', 2, CURRENT_TIMESTAMP), 'Via Toledo 4', 8.00,  24, CURRENT_TIMESTAMP),
    (105, 12, (SELECT id FROM game WHERE name = 'Lorcana'),             'Enter Card',   'Lorcana Open',         'Costruzione aperta, 100 punti.',      DATEADD('DAY', 9, CURRENT_TIMESTAMP), 'Via Toledo 4', 9.00,  20, CURRENT_TIMESTAMP),
    (106, 12, (SELECT id FROM game WHERE name = 'Flesh and Blood'),     'Enter Card',   'FAB Blitz Night',      'Blitz, mazzi prestito disponibili.',   DATEADD('DAY', 14, CURRENT_TIMESTAMP), 'Via Toledo 4', 10.00, 16, CURRENT_TIMESTAMP),
    (107, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),               'Mondo Gaming', 'Pokémon League Challenge', 'Standard, 4 round.',                 DATEADD('DAY', 1,  CURRENT_TIMESTAMP), 'Via Fanti 12', 5.00,  32, CURRENT_TIMESTAMP),
    (108, 11, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),      'Mondo Gaming', 'Commander Night',         'Casual commander, portate il mazzo.',  DATEADD('DAY', 3,  CURRENT_TIMESTAMP), 'Via Fanti 12', 3.00,  20, CURRENT_TIMESTAMP),
    (109, 11, (SELECT id FROM game WHERE name = 'One Piece Card Game'),       'Mondo Gaming', 'OP08 Release Event',      'Draft OP08, premi in store.',         DATEADD('DAY', 5,  CURRENT_TIMESTAMP), 'Via Fanti 12', 12.00, 16, CURRENT_TIMESTAMP),
    (110, 11, (SELECT id FROM game WHERE name = 'Digimon Card Game'),         'Mondo Gaming', 'Digimon Weekly',          'Best-of-3.',                          DATEADD('DAY', 6,  CURRENT_TIMESTAMP), 'Via Fanti 12', 8.00,  12, CURRENT_TIMESTAMP),
    (111, 12, (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'),                 'Enter Card',   'Yu-Gi-Oh! Locals',        'Formato avanzato, top cut.',          DATEADD('DAY', 8,  CURRENT_TIMESTAMP), 'Via Toledo 4', 6.00,  24, CURRENT_TIMESTAMP),
    (112, 12, (SELECT id FROM game WHERE name = 'Lorcana'),                   'Enter Card',   'Lorcana Set Championship','Costruito, top 8.',                   DATEADD('DAY', 11, CURRENT_TIMESTAMP), 'Via Toledo 4', 10.00, 20, CURRENT_TIMESTAMP),
    (113, 12, (SELECT id FROM game WHERE name = 'Flesh and Blood'),           'Enter Card',   'FAB Armory',              'Blitz armory, premi promo.',          DATEADD('DAY', 12, CURRENT_TIMESTAMP), 'Via Toledo 4', 5.00,  16, CURRENT_TIMESTAMP),
    (114, 12, (SELECT id FROM game WHERE name = 'KeyForge'),                  'Enter Card',   'KeyForge Unique',         'Sealed deck, archon.',                DATEADD('DAY', 13, CURRENT_TIMESTAMP), 'Via Toledo 4', 7.00,  12, CURRENT_TIMESTAMP),
    (115, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),               'Mondo Gaming', 'Pokémon Cup',             'Standard, premi booster.',            DATEADD('DAY', 15, CURRENT_TIMESTAMP), 'Via Fanti 12', 15.00, 24, CURRENT_TIMESTAMP),
    (116, 12, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),      'Enter Card',   'MTG Pauper',              'Pauper, 3 round.',                    DATEADD('DAY', 16, CURRENT_TIMESTAMP), 'Via Toledo 4', 4.00,  16, CURRENT_TIMESTAMP);

INSERT INTO event_signup (event_id, user_account_id, price_at_signup, created_at) VALUES
    (101, 21, 10.00, CURRENT_TIMESTAMP),
    (101, 22, 10.00, CURRENT_TIMESTAMP),
    (101, 23, 10.00, CURRENT_TIMESTAMP),
    (102, 21, 15.00, CURRENT_TIMESTAMP),
    (102, 23, 15.00, CURRENT_TIMESTAMP),
    (104, 22, 8.00,  CURRENT_TIMESTAMP),
    (104, 23, 8.00,  CURRENT_TIMESTAMP),
    (107, 21, 5.00,  CURRENT_TIMESTAMP),
    (107, 22, 5.00,  CURRENT_TIMESTAMP),
    (107, 23, 5.00,  CURRENT_TIMESTAMP),
    (109, 21, 12.00, CURRENT_TIMESTAMP),
    (109, 22, 12.00, CURRENT_TIMESTAMP),
    (111, 23, 6.00,  CURRENT_TIMESTAMP),
    (113, 21, 5.00,  CURRENT_TIMESTAMP),
    (113, 22, 5.00,  CURRENT_TIMESTAMP),
    (115, 21, 15.00, CURRENT_TIMESTAMP),
    (115, 22, 15.00, CURRENT_TIMESTAMP),
    (115, 23, 15.00, CURRENT_TIMESTAMP);
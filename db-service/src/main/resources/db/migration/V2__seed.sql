INSERT INTO account (id, email, password_hash, role, banned, created_at) VALUES
    (1,  'admin@tcgivent.it', '$2a$12$3ciQu8PIYeT//ai1uUl.7u0pWdeeBMg26YBrsL0aHErXErHpWNfWe', 'ADMIN', false, now()),
    (11, 'store1@test.it',    '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'HOST',  false, now()),
    (12, 'store2@test.it',    '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'HOST',  false, now()),
    (21, 'mario@test.it',     '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, now()),
    (22, 'luigi@test.it',     '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, now()),
    (23, 'anna@test.it',      '$2a$12$mbR3SWWpr32iKtjRwKyp7OcT/0uaCPSDh8h7X/31I8I5kRxgvB3/a', 'USER',  false, now());

INSERT INTO host_profile (id, account_id, first_name, last_name, birth_date, store_name, city, address, tax_code, phone) VALUES
    (11, 11, 'Giulia', 'Rossi',   DATE '1990-03-14', 'Mondo Gaming', 'Milano', 'Via Fanti 12', 'MRZGXA80B14F205X', '02 5123 4567'),
    (12, 12, 'Marco',  'Bianchi', DATE '1985-07-02', 'Enter Card',   'Napoli', 'Via Toledo 4', 'BNCMRG85L02F839Y', '081 7654 321'),
    (1,  1,  'Admin', 'TCG Ivent', DATE '1990-01-01', 'TCG Ivent HQ', 'Milano', 'Via Roma 1',      'ADMN000000000000', '02 0000 0000');

INSERT INTO user_profile (id, account_id, username, city) VALUES
    (21, 21, 'mario92', 'Roma'),
    (22, 22, 'luigT',   'Torino'),
    (23, 23, 'anna_x',  'Milano');

INSERT INTO user_favorite (user_profile_id, game_id) VALUES
    ((SELECT id FROM user_profile WHERE username = 'mario92'), (SELECT id FROM game WHERE name = 'Pokémon TCG')),
    ((SELECT id FROM user_profile WHERE username = 'mario92'), (SELECT id FROM game WHERE name = 'One Piece Card Game')),
    ((SELECT id FROM user_profile WHERE username = 'luigT'),   (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'));

INSERT INTO events (id, host_account_id, game_id, store_name, title, description, date_time, city, address, price, max_participants, created_at) VALUES
    (101, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),         'Mondo Gaming', 'Torneo Pokémon Lap 1',   'Formato Lap classico, 3 round.',                       date_trunc('day', now()) + INTERVAL '4 days'  + INTERVAL '18 hours', 'Milano', 'Via Fanti 12',          10.00, 16, now()),
    (102, 11, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),'Mondo Gaming', 'Draft Modern',           'Mazzo incluso, premi in promo pack.',                  date_trunc('day', now()) + INTERVAL '7 days'  + INTERVAL '20 hours', 'Milano', 'Via Fanti 12',          15.00, 12, now()),
    (103, 11, (SELECT id FROM game WHERE name = 'One Piece Card Game'), 'Mondo Gaming', 'OP07 Torneo',            'Best-of-1, registro opzionale TCG+.',                  date_trunc('day', now()) + INTERVAL '10 days' + INTERVAL '21 hours',  'Sesto San Giovanni', 'Via Fanti 12',   12.50, 16, now()),
    (104, 12, (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'),           'Enter Card',   ' qualifiers Yu-Gi-Oh!',  'Formato pauper conf., bye per top 8.',                 date_trunc('day', now()) + INTERVAL '2 days'  + INTERVAL '19 hours', 'Napoli', 'Via Toledo 4',          8.00,  24, now()),
    (105, 12, (SELECT id FROM game WHERE name = 'Lorcana'),             'Enter Card',   'Lorcana Open',           'Costruzione aperta, 100 punti.',                      date_trunc('day', now()) + INTERVAL '9 days'  + INTERVAL '15 hours', 'Napoli', 'Via Toledo 4',          9.00,  20, now()),
    (106, 12, (SELECT id FROM game WHERE name = 'Flesh and Blood'),     'Enter Card',   'FAB Blitz Night',        'Blitz, mazzi prestito disponibili.',                   date_trunc('day', now()) + INTERVAL '14 days' + INTERVAL '19 hours', 'Napoli', 'Via Toledo 4',          10.00, 16, now()),
    (107, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),               'Mondo Gaming', 'Pokémon League Challenge', 'Standard, 4 round.',                 date_trunc('day', now()) + INTERVAL '1 days'  + INTERVAL '18 hours', 'Milano', 'Via Fanti 12',          5.00,  32, now()),
    (108, 11, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),      'Mondo Gaming', 'Commander Night',         'Casual commander, portate il mazzo.',  date_trunc('day', now()) + INTERVAL '3 days'  + INTERVAL '20 hours', 'Milano', 'Via Fanti 12',          3.00,  20, now()),
    (109, 11, (SELECT id FROM game WHERE name = 'One Piece Card Game'),       'Mondo Gaming', 'OP08 Release Event',      'Draft OP08, premi in store.',         date_trunc('day', now()) + INTERVAL '5 days'  + INTERVAL '21 hours', 'Milano', 'Via Fanti 12',          12.00, 16, now()),
    (110, 11, (SELECT id FROM game WHERE name = 'Digimon Card Game'),         'Mondo Gaming', 'Digimon Weekly',          'Best-of-3.',                          date_trunc('day', now()) + INTERVAL '6 days'  + INTERVAL '19 hours', 'Milano', 'Via Fanti 12',          8.00,  12, now()),
    (111, 12, (SELECT id FROM game WHERE name = 'Yu-Gi-Oh!'),                 'Enter Card',   'Yu-Gi-Oh! Locals',        'Formato avanzato, top cut.',          date_trunc('day', now()) + INTERVAL '8 days'  + INTERVAL '19 hours', 'Napoli', 'Via Toledo 4',          6.00,  24, now()),
    (112, 12, (SELECT id FROM game WHERE name = 'Lorcana'),                   'Enter Card',   'Lorcana Set Championship','Costruito, top 8.',                   date_trunc('day', now()) + INTERVAL '11 days' + INTERVAL '15 hours', 'Napoli', 'Via Toledo 4',          10.00, 20, now()),
    (113, 12, (SELECT id FROM game WHERE name = 'Flesh and Blood'),           'Enter Card',   'FAB Armory',              'Blitz armory, premi promo.',          date_trunc('day', now()) + INTERVAL '12 days' + INTERVAL '19 hours', 'Napoli', 'Via Toledo 4',          5.00,  16, now()),
    (114, 12, (SELECT id FROM game WHERE name = 'KeyForge'),                  'Enter Card',   'KeyForge Unique',         'Sealed deck, archon.',                date_trunc('day', now()) + INTERVAL '13 days' + INTERVAL '15 hours', 'Napoli', 'Via Toledo 4',          7.00,  12, now()),
    (115, 11, (SELECT id FROM game WHERE name = 'Pokémon TCG'),               'Mondo Gaming', 'Pokémon Cup',             'Standard, premi booster.',            date_trunc('day', now()) + INTERVAL '15 days' + INTERVAL '18 hours', 'Milano', 'Via Fanti 12',          15.00, 24, now()),
    (116, 12, (SELECT id FROM game WHERE name = 'Magic: The Gathering'),      'Enter Card',   'MTG Pauper',              'Pauper, 3 round.',                    date_trunc('day', now()) + INTERVAL '16 days' + INTERVAL '20 hours', 'Napoli', 'Via Toledo 4',          4.00,  16, now());

-- Seed per-identifier lock buckets for the login rate limiter (H2 dev db).
-- Bucket id 1 was seeded by V5; add the remaining 2..64 so that
-- LoginRateLimitService can lock per-identifier buckets instead of a single
-- global row, removing cross-email serialization under load.
INSERT INTO login_rate_limit_mutex (id) VALUES
    (2), (3), (4), (5), (6), (7), (8), (9), (10),
    (11), (12), (13), (14), (15), (16), (17), (18), (19), (20),
    (21), (22), (23), (24), (25), (26), (27), (28), (29), (30),
    (31), (32), (33), (34), (35), (36), (37), (38), (39), (40),
    (41), (42), (43), (44), (45), (46), (47), (48), (49), (50),
    (51), (52), (53), (54), (55), (56), (57), (58), (59), (60),
    (61), (62), (63), (64);

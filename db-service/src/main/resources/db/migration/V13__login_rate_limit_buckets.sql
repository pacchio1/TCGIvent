-- Seed per-identifier lock buckets for the login rate limiter.
-- Bucket id 1 was seeded by V5; add the remaining 2..64 so that
-- LoginRateLimitService can lock per-identifier buckets instead of a single
-- global row, removing cross-email serialization under load.
INSERT INTO login_rate_limit_mutex (id)
SELECT generate_series(2, 64);

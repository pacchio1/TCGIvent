# JWT key setup

The private signing key is loaded from `JWT_PRIVATE_KEY_PATH`; it is not packaged in the application. Generate a local key pair before starting either Compose stack:

```bash
./db-service/generate-jwt-keys.sh
```

The private key is written to the ignored `db-service/secrets/privateKey.pem`; the matching public key is written to the application resources and is safe to distribute. Compose mounts the private key read-only at `/run/secrets/jwt_private_key`.

The API returns the JWT only as an `HttpOnly`, `SameSite=Strict` cookie with a 24-hour lifetime; production Compose also sets `Secure`. The frontend keeps only the role and account ID in memory and removes any token left by the previous local-storage implementation. The production Nginx config adds a Content Security Policy. HttpOnly prevents scripts from reading and exfiltrating the JWT; an XSS payload running in the page could still make authenticated requests while it is active.

Login throttling allows five failed attempts per normalized email in a rolling 15-minute window and returns HTTP 429 with `Retry-After`. Database reservations reuse a set of per-identifier lock buckets (`login_rate_limit_mutex`, 64 rows): attempts from the same email serialize, closing the brute-force race, while attempts from different emails take different lock rows and run in parallel, avoiding a single global lock hot-spot across requests and app instances. Production Nginx also limits login requests by client IP; the API port is intentionally not published in the production Compose stack so clients cannot bypass that edge limit. Local development keeps the API port available and still enforces the per-email limit.

The production admin password comes from a Docker secret file, not from `.env` or the container environment: Compose mounts `db-service/secrets/adminPassword.txt` (host mode `0600`, ignored by Git); the entrypoint copies it to a `0400` file owned by `app`, passes `-Dapp.admin.password-file=/app/admin_password`, and then drops privileges. Create or rotate it with `./db-service/set-admin-password.sh`, then recreate the API. The API validates the secret at startup and synchronizes the seeded admin account to that value. The password must be at least 12 characters and at most 72 UTF-8 bytes. The `APP_ADMIN_PASSWORD` environment fallback is kept only for development.

Passwords are hashed with bcrypt cost 12 and limited to 72 UTF-8 bytes. Login always performs a bcrypt check, using a dummy hash for unknown emails, to reduce account-enumeration timing differences. Registration and profile inputs are length-limited, and event signup locks the event row to prevent overbooking under concurrency.

The Postgres seed historically created demo accounts with known passwords (`store1@test.it`, etc.). Migration `V7__remove_demo_accounts.sql` deletes them in production (their profiles, events and signups cascade). Demo accounts and demo events remain only in the H2 development database.

Photo uploads are capped at 5 MB, require a valid base64 payload and are accepted only when the declared MIME type matches the file signature (JPEG/PNG/WebP). Files are served with `X-Content-Type-Options: nosniff`; generated names are random and path resolution is confined to the photos directory.

Production containers run the API process as an unprivileged user and Nginx via `nginx-unprivileged`, both with `no-new-privileges`. The private key is `0600` on the host and mounted read-only by Compose; the entrypoint copies it to a `0400` file owned by the `app` user, drops privileges and starts the JVM. `.env` should be `0600`. Nginx rate-limits login (10 requests/minute per IP) and registration (5 requests/minute per IP) and adds CSP, `Permissions-Policy` and cross-origin isolation headers. TLS termination is external; keep `JWT_COOKIE_SECURE=true` and add HSTS at the TLS terminator.

Run the generator again only to rotate keys. Rotation replaces both keys, invalidates all existing JWTs, and requires rebuilding/redeploying the API. Production deployments should store the private key in their secret manager and provide the matching public key through the deployment process. Never commit the private key.

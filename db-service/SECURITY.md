# JWT key setup

The private signing key is loaded from `JWT_PRIVATE_KEY_PATH`; it is not packaged in the application. Generate a local key pair before starting either Compose stack:

```bash
./db-service/generate-jwt-keys.sh
```

The private key is written to the ignored `db-service/secrets/privateKey.pem`; the matching public key is written to the application resources and is safe to distribute. Compose mounts the private key read-only at `/run/secrets/jwt_private_key`.

The API returns the JWT only as an `HttpOnly`, `SameSite=Strict` cookie with a 24-hour lifetime; production Compose also sets `Secure`. The frontend keeps only the role and account ID in memory and removes any token left by the previous local-storage implementation. The production Nginx config adds a Content Security Policy. HttpOnly prevents scripts from reading and exfiltrating the JWT; an XSS payload running in the page could still make authenticated requests while it is active.

Login throttling allows five failed attempts per normalized email in a rolling 15-minute window and returns HTTP 429 with `Retry-After`. Database reservations serialize checks across simultaneous requests and app instances. Production Nginx also limits login requests by client IP; the API port is intentionally not published in the production Compose stack so clients cannot bypass that edge limit. Local development keeps the API port available and still enforces the per-email limit.

The production admin password comes from `ADMIN_PASSWORD` in `.env`. The API validates it at startup and synchronizes the seeded admin account to that value; changing the variable takes effect on the next API restart.

Run the generator again only to rotate keys. Rotation replaces both keys, invalidates all existing JWTs, and requires rebuilding/redeploying the API. Production deployments should store the private key in their secret manager and provide the matching public key through the deployment process. Never commit the private key.

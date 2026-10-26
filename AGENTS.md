# tcgIvent

Full-stack TCG event app: Quarkus backend (`db-service/`) + Angular 22 frontend (`web/`) + Postgres.

## Commands

### Docker (build e run)
```bash
docker compose up -d --build                              # prod (Postgres, restart unless-stopped)
docker compose -f docker-compose.dev.yml up --build       # dev (H2)
```

Non servono Java/Maven/Node/npm sul host: ogni servizio ha il suo Dockerfile e viene compilato nel container.

### Verifiche nel container
```bash
docker compose -f docker-compose.dev.yml run --rm api mvn -q compile
docker compose -f docker-compose.dev.yml run --rm web sh -c "npm install && npm run build"
```

## Architecture

- Backend: `org.tcgivent` package, Panache entities, Flyway migrations in `db/migration` (Postgres) and `db/migration-h2` (H2).
- Auth: JWT RS256, keys at `src/main/resources/{privateKey,publicKey}.pem`. Claims use `groups` (not `roles`). `BcryptUtil.matches` requires `$2a$` prefix hashes.
- Roles: `USER, HOST, ADMIN`. Admin has a host_profile seeded (account_id=1) so it can create events.
- Prod admin password: Docker secret at `db-service/secrets/adminPassword.txt`; the API entrypoint passes `-Dapp.admin.password-file`. Do not use `ADMIN_PASSWORD` in prod `.env`.
- Photo upload: binary → base64 JSON to `/api/me/photo` and `/api/events/{id}/photo`.
- H2 sequences: lowercase unquoted names (e.g. `events_seq`) to match Hibernate's folded identifiers.

## Key gotchas

- Quarkus env var for `db-kind` is `QUARKUS_DATASOURCE_DB_KIND` (single underscore). Double underscore maps to wrong property.
- `mp.jwt.sign.key.location` doesn't work; keys are read manually from classpath in `AuthService.issueToken`.
- `@Consumes(MULTIPART_FORM_DATA)` with `FileUpload` requires unavailable extension; use `@Consumes(WILDCARD)` with `byte[]` or base64 JSON instead.
- Angular proxy in Docker must target `http://api:8080` (see `proxy.conf.docker.json`), not localhost.
- Frontend role check uses `groups` from JWT, not `roles`.
- Dev compose web uses `node:22` (not alpine) due to native binding issues.
- Never combine `pkill -f "quarkus"` with a command containing "quarkus:dev" in the same shell call.

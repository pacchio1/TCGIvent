# tcgIvent

Full-stack TCG event app: Quarkus backend (`db-service/`) + Angular 22 frontend (`web/`) + Postgres.

## Commands

### Backend (Quarkus, Java 25)
```bash
cd db-service
JAVA_HOME=/home/linuxbrew/.linuxbrew/opt/openjdk@25 ./mvnw quarkus:dev   # dev, H2
JAVA_HOME=/home/linuxbrew/.linuxbrew/opt/openjdk@25 ./mvnw -q compile    # typecheck
```
Dev needs env vars: `QUARKUS_DATASOURCE_DB_KIND=h2`, `QUARKUS_DATASOURCE_JDBC_URL=jdbc:h2:mem:tcgivent;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1`, `QUARKUS_DATASOURCE_DB_VERSION=2.3.232`, `FLYWAY_LOCATIONS=db/migration-h2`.

### Frontend (Angular 22)
```bash
cd web && npm install && npm run start          # dev server :4200 with proxy
cd web && npm run build -- --configuration production  # build
```

### Docker
```bash
# prod (Postgres)
cp .env.example .env && docker compose up -d --build
# dev (H2)
docker compose -f docker-compose.dev.yml up --build
```

## Architecture

- Backend: `org.tcgivent` package, Panache entities, Flyway migrations in `db/migration` (Postgres) and `db/migration-h2` (H2).
- Auth: JWT RS256, keys at `src/main/resources/{privateKey,publicKey}.pem`. Claims use `groups` (not `roles`). `BcryptUtil.matches` requires `$2a$` prefix hashes.
- Roles: `USER, HOST, ADMIN`. Admin has a host_profile seeded (account_id=1) so it can create events.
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

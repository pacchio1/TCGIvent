# Avvio dell'applicazione TCG Event

## Prerequisiti
- Docker + Docker Compose (per prod)
- Java 25 + Maven (per dev backend)
- Node 22 + npm (per dev frontend)

## Produzione (Postgres)

```bash
cp .env.example .env
# modifica .env: imposta POSTGRES_PASSWORD e una ADMIN_PASSWORD unica (almeno 12 caratteri)
./db-service/generate-jwt-keys.sh
docker compose up -d --build
```

- Frontend: http://localhost:4200
- Stop: `docker compose down`
- Reset dati: `docker compose down -v && docker compose up -d --build`

### Recupero checksum Flyway

Se l'API non parte e i log segnalano un checksum diverso per una migrazione già applicata, esegui la riparazione una sola volta:

```bash
docker compose run --rm -e QUARKUS_FLYWAY_REPAIR_AT_START=true api
```

Attendi nei log che Flyway completi la riparazione e le migrazioni e che Quarkus risulti avviato, poi interrompi il comando con `Ctrl+C`. Avvia quindi l'API normalmente:

```bash
docker compose up -d api
```

Non lasciare `QUARKUS_FLYWAY_REPAIR_AT_START` attivo nelle normali esecuzioni.

## Sviluppo (H2 in-memory)

Backend:
```bash
cd db-service
JAVA_HOME=/home/linuxbrew/.linuxbrew/opt/openjdk@25 \
QUARKUS_DATASOURCE_DB_KIND=h2 \
'QUARKUS_DATASOURCE_JDBC_URL=jdbc:h2:mem:tcgivent;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH' \
QUARKUS_DATASOURCE_DB_VERSION=2.3.232 \
FLYWAY_LOCATIONS=db/migration-h2 \
./mvnw quarkus:dev
```

Frontend (in un altro terminale):
```bash
cd web
npm install
npm run start
```

- Frontend: http://localhost:4200
- API: http://localhost:8080
- Dev UI Quarkus: http://localhost:8080/q/dev-ui

Oppure con Docker Compose dev:
```bash
docker compose -f docker-compose.dev.yml up --build
```

## Account di test

| Email | Password | Ruolo |
|---|---|---|
| admin@tcgivent.it | valore di `ADMIN_PASSWORD` nel file `.env` (dev senza `.env`: `Dev-Admin-Password-1`) | ADMIN |
| store1@test.it | test1234 | HOST (Mondo Gaming Milano) |
| store2@test.it | test1234 | HOST (Enter Card Napoli) |
| mario@test.it | test1234 | USER |
| luigi@test.it | test1234 | USER |
| anna@test.it | test1234 | USER |

## Note
- Il banner iframe Pokémon TCG è visibile nella pagina di creazione evento (host).
- Le foto vengono salvate in `./data/photos` (dev) o volume Docker `photos` (prod).

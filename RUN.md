# Avvio dell'applicazione TCG Event

## Prerequisiti
- Docker + Docker Compose

Java, Maven, Node e npm non servono sul host: build e avvio avvengono nei container.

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
- I container prod hanno `restart: unless-stopped`: ripartono dopo crash/reboot finché non li fermi esplicitamente.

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

Tutto in Docker (nessun tool locale richiesto):
```bash
docker compose -f docker-compose.dev.yml up --build
```

- Frontend: http://localhost:4200
- API: http://localhost:8080
- Dev UI Quarkus: http://localhost:8080/q/dev-ui

Dopo una modifica a `pom.xml` o `package.json` ricostruisci con:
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

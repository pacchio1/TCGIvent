# Avvio dell'applicazione TCG Event

## Prerequisiti
- Docker + Docker Compose

Java, Maven, Node e npm non servono sul host: build e avvio avvengono nei container.

## Produzione (Postgres)

```bash
cp .env.example .env
chmod 600 .env
# modifica .env: imposta POSTGRES_PASSWORD
./db-service/generate-jwt-keys.sh
./db-service/set-admin-password.sh
docker compose up -d --build
```

- Frontend: http://localhost:4200
- Stop: `docker compose down`
- Reset dati: `docker compose down -v && docker compose up -d --build`
- I container prod hanno `restart: unless-stopped`: ripartono dopo crash/reboot finché non li fermi esplicitamente.
- API e Nginx non girano come root; i container usano `no-new-privileges`.
- La password admin non sta nel `.env`: viene letta dal Docker secret `db-service/secrets/adminPassword.txt` (credenziale `0600`, ignorata da Git). Per cambiarla: `./db-service/set-admin-password.sh` e poi `docker compose up -d --force-recreate api`.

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

## Account di test (solo sviluppo H2)

Questi account e gli eventi demo esistono solo nel database H2 di sviluppo. In produzione la migrazione `V7__remove_demo_accounts.sql` elimina gli account demo con credenziali note; l'admin usa la password del Docker secret `adminPassword.txt`.

| Email | Password | Ruolo |
|---|---|---|
| admin@tcgivent.it | `Dev-Admin-Password-1` (solo dev H2; in prod è il Docker secret `adminPassword.txt`) | ADMIN |
| store1@test.it | test1234 | HOST (Mondo Gaming Milano) |
| store2@test.it | test1234 | HOST (Enter Card Napoli) |
| mario@test.it | test1234 | USER |
| luigi@test.it | test1234 | USER |
| anna@test.it | test1234 | USER |

## Note
- Il banner iframe Pokémon TCG è visibile nella pagina di creazione evento (host).
- Le foto vengono salvate in `./data/photos` (dev) o volume Docker `photos` (prod).

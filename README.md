# TCG Event — Deploy di produzione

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

## Note

- Le foto vengono salvate nel volume Docker `photos` (prod).
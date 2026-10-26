#!/bin/sh
set -eu

if [ -f /run/secrets/jwt_private_key ]; then
    umask 077
    cp /run/secrets/jwt_private_key /app/jwt_private_key.pem
    chown app:app /app/jwt_private_key.pem
    chmod 400 /app/jwt_private_key.pem
    export JWT_PRIVATE_KEY_PATH=/app/jwt_private_key.pem
elif [ -z "${JWT_PRIVATE_KEY_PATH:-}" ]; then
    echo "JWT private key not found at /run/secrets/jwt_private_key and JWT_PRIVATE_KEY_PATH is unset" >&2
    exit 1
fi

ADMIN_PASSWORD_PROPERTY=
ADMIN_PASSWORD_SOURCE=
if [ -f /run/secrets/admin_password ]; then
    ADMIN_PASSWORD_SOURCE=/run/secrets/admin_password
elif [ -n "${ADMIN_PASSWORD_FILE:-}" ] && [ -f "${ADMIN_PASSWORD_FILE}" ]; then
    ADMIN_PASSWORD_SOURCE=${ADMIN_PASSWORD_FILE}
fi

if [ -n "${ADMIN_PASSWORD_SOURCE}" ]; then
    umask 077
    cp "${ADMIN_PASSWORD_SOURCE}" /app/admin_password
    chown app:app /app/admin_password
    chmod 400 /app/admin_password
    ADMIN_PASSWORD_PROPERTY="-Dapp.admin.password-file=/app/admin_password"
elif [ -z "${APP_ADMIN_PASSWORD:-}" ]; then
    echo "Admin password not provided: mount /run/secrets/admin_password or set APP_ADMIN_PASSWORD (dev only)" >&2
    exit 1
fi

exec su-exec app:app java ${ADMIN_PASSWORD_PROPERTY} -jar /app/quarkus-app/quarkus-run.jar "$@"

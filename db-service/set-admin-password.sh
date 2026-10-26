#!/bin/sh
set -eu

cd "$(dirname "$0")"
mkdir -p secrets
umask 077

printf 'Password admin (min 12 caratteri): ' >&2
stty -echo 2>/dev/null || true
IFS= read -r password
stty echo 2>/dev/null || true
printf '\n' >&2

bytes=$(printf '%s' "$password" | wc -c | tr -d ' ')
if [ "${#password}" -lt 12 ] || [ "$bytes" -gt 72 ]; then
    echo "La password deve avere almeno 12 caratteri e non superare 72 byte UTF-8" >&2
    exit 1
fi

printf '%s\n' "$password" > secrets/adminPassword.txt
chmod 600 secrets/adminPassword.txt
printf 'Password admin scritta in %s\n' "$PWD/secrets/adminPassword.txt"

#!/bin/sh
set -eu

cd "$(dirname "$0")"
mkdir -p secrets
umask 077
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out secrets/privateKey.pem
openssl pkey -in secrets/privateKey.pem -pubout -out src/main/resources/publicKey.pem
chmod 600 secrets/privateKey.pem
chmod 644 src/main/resources/publicKey.pem

printf '%s\n' "JWT keys generated. Keep secrets/privateKey.pem private and rebuild the API image."

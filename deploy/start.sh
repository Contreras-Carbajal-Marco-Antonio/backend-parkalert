#!/bin/bash
# Arranque de ParkAlert API (lo invoca PM2). Carga las variables de .env y ejecuta el JAR.
cd /var/www/parkalert/production/backend || exit 1
set -a
. ./.env
set +a
exec java -Xms128m -Xmx384m -XX:+ExitOnOutOfMemoryError \
  -Duser.timezone=America/Mexico_City \
  -jar parkalert-api.jar \
  --spring.profiles.active=mysql \
  --server.address=127.0.0.1 \
  --server.port="${PORT}"

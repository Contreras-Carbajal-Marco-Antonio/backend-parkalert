# Despliegue de ParkAlert API

Producción: servidor Hostinger, consumida por IP en `http://82.180.161.33/api/v1/`.

```
Internet -> nginx :80 (server_name 82.180.161.33, location /api/v1/) -> 127.0.0.1:8080 (Spring Boot, PM2: parkalert-api)
```

| Archivo | Destino en el servidor |
| --- | --- |
| `start.sh` | `/var/www/parkalert/production/backend/start.sh` |
| `env.example` | `/var/www/parkalert/production/backend/.env` (llenar, `chmod 600`) |
| `nginx-parkalert.conf` | `/etc/nginx/sites-available/parkalert` (+ symlink en `sites-enabled`) |

## Primera instalación

```bash
apt install -y openjdk-21-jre-headless
mkdir -p /var/www/parkalert/production/backend/logs
# Base de datos
mysql -u superadmin -p -e "CREATE DATABASE parkalert_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
  CREATE USER 'parkalert_prod'@'localhost' IDENTIFIED BY '<password>';
  GRANT ALL PRIVILEGES ON parkalert_prod.* TO 'parkalert_prod'@'localhost'; FLUSH PRIVILEGES;"
# Proceso persistente
cd /var/www/parkalert/production/backend
pm2 start start.sh --name parkalert-api --interpreter bash --cwd "$PWD" \
  --max-memory-restart 600M --restart-delay 5000 \
  --output logs/out.log --error logs/error.log --time
pm2 save          # pm2-root (systemd) lo restaura al reiniciar el servidor
# Nginx
ln -s /etc/nginx/sites-available/parkalert /etc/nginx/sites-enabled/parkalert
nginx -t && systemctl reload nginx
```

## Actualizar versión

```bash
./mvnw -DskipTests package
scp target/parkalert-api-0.0.1-SNAPSHOT.jar root@82.180.161.33:/var/www/parkalert/production/backend/parkalert-api.jar
ssh root@82.180.161.33 'pm2 restart parkalert-api && pm2 logs parkalert-api --lines 30 --nostream'
```

## Operación

```bash
pm2 list
pm2 logs parkalert-api --lines 50 --nostream
curl -s -o /dev/null -w "%{http_code}\n" http://82.180.161.33/api/v1/estacionamientos
```

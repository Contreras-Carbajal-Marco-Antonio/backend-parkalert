# ParkAlert API

## Integrantes del equipo

| Nombre | Matrícula |
|--------|-----------|
| Contreras Carbajal Marco Antonio | 20253DS010 |
| Nombre del integrante | Matrícula |
| Nombre del integrante | Matrícula |
| Nombre del integrante | Matrícula |

## Descripción

API REST de ParkAlert, una solución para encontrar y compartir estacionamiento en tiempo real. La consume la app
Android del repositorio [ParkAlert](https://github.com/Contreras-Carbajal-Marco-Antonio/ParkAlert).

- Registra usuarios **clientes** (conductores) y **anfitriones** (dueños de cocheras), y les permite iniciar sesión
  y recuperar la contraseña con un código que llega por correo.
- Devuelve los estacionamientos disponibles ordenados por distancia a la ubicación del cliente.
- Controla las reservas: al reservar se descuenta un cupo y al cancelar o salir se libera.

Está hecha con Spring Boot 4 y Java 21, usa Spring Data JPA con MySQL (o H2 en desarrollo) y envía los correos por
SMTP. Las respuestas son JSON en `snake_case`.

## Ejecución

Requisito: Java 21.

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
./mvnw test                 # pruebas
```

- La API queda en `http://localhost:8080/api/v1/`.
- Por defecto usa una base **H2** local (no hay que instalar nada) y crea usuarios de prueba:
  `cliente@parkalert.mx` y `admin@parkalert.mx`, contraseña `123`.
- Para usar **MySQL**, define `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` y arranca con el perfil `mysql`:
  `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`
- Para enviar correos, define `MAIL_USERNAME` y `MAIL_PASSWORD`. Sin ellas, el código de recuperación se
  muestra en la consola.

## Endpoints (`/api/v1`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `auth/login` | Iniciar sesión |
| POST | `usuarios` | Registrar usuario (cliente o anfitrión) |
| POST | `auth/recovery-code` | Enviar al correo el código de recuperación |
| POST | `auth/verify-code` | Validar el código |
| PUT | `usuarios/password` | Restablecer la contraseña |
| PUT | `usuarios/{id}/perfil` | Actualizar perfil: nombre, teléfono y auto (cliente) o negocio (anfitrión) |
| PUT | `usuarios/{id}/vehiculo` | Actualizar solo el auto y las placas |
| GET | `estacionamientos?lat=&lng=` | Lugares disponibles, ordenados por distancia |
| POST | `estacionamientos` | Publicar un estacionamiento (anfitrión) |
| GET / PUT / DELETE | `estacionamientos/{id}` | Ver, editar o eliminar un estacionamiento |
| PUT | `estacionamientos/{id}/estado` | Marcar como libre u ocupado |
| PUT | `estacionamientos/{id}/cupos` | Cambiar los cupos disponibles |
| PUT | `estacionamientos/{id}/reservar` | Reservar un lugar |
| GET | `reservas?client_id=` | Reservas del cliente |
| PUT / DELETE | `reservas/{id}` | Cambiar el estado de la reserva o cancelarla |
| GET | `anfitrion/{id}/espacios` | Espacios del anfitrión |
| GET | `anfitrion/{id}/reservas` | Clientes en camino a los espacios del anfitrión |

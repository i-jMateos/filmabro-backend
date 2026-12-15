# Filmabro — Backend

API REST de **Filmabro**, una app de micro‑misiones hiperlocales: alguien publica una misión ("¿hay cola en la pescadería?", "cómprame esto", "enséñame cómo está la playa") y un **Bro** cercano la acepta y la completa a cambio de una recompensa.

La app iOS (SwiftUI) está en [FilmaBRO](https://github.com/i-jMateos/FilmaBRO).

## Tecnologías

- **Java 21** · **Spring Boot 3.3.5** · Maven
- **Spring Data JPA / Hibernate 6** · **PostgreSQL**
- **Spring Security** con **JWT** (`spring-boot-starter-oauth2-resource-server`, firma HS256)
- Contraseñas con **BCrypt**
- Validación con Jakarta Bean Validation (`@Valid`)

## Funcionalidades

- Registro y login con token JWT (válido 7 días). La API es *stateless*: cada petición lleva su token.
- Publicar misiones con ubicación, recompensa, urgencia, requisitos de foto/vídeo y hora límite para cancelar.
- **Máquina de estados** de la misión, con todas las reglas en un solo sitio (`MissionStatus.canTransitionTo`).
- **Permisos por rol**: el backend comprueba quién hace cada paso a partir del token.
- Perfil público de usuario (sin datos privados).

## Ciclo de vida de una misión

```mermaid
stateDiagram-v2
    [*] --> PUBLISHED
    PUBLISHED --> ACCEPTED: un Bro la acepta
    ACCEPTED --> PUBLISHED: el Bro cancela (antes de la hora límite)
    ACCEPTED --> IN_PROGRESS: el Bro empieza
    IN_PROGRESS --> WAITING_FOR_CONFIRMATION: el Bro la marca como hecha
    WAITING_FOR_CONFIRMATION --> COMPLETED: quien la publicó confirma
    PUBLISHED --> CANCELLED
    PUBLISHED --> EXPIRED
    ACCEPTED --> CANCELLED
    IN_PROGRESS --> CANCELLED
```

Cada cambio de estado se valida en este orden:

| Comprobación | Si falla |
|---|---|
| ¿Existe la misión? | `404 Not Found` |
| ¿Le toca a este usuario? (rol) | `403 Forbidden` |
| ¿Lo permite la máquina de estados? | `409 Conflict` |

## Endpoints

| Método | Ruta | Acceso | Qué hace |
|---|---|---|---|
| POST | `/auth/register` | público | Crea una cuenta |
| POST | `/auth/login` | público | Devuelve `{ token, user }` |
| GET | `/auth/me` | token | Datos del usuario del token |
| GET | `/users/{id}` | público | Perfil público (nombre, valoración) |
| GET | `/missions` | público | Lista de misiones |
| GET | `/missions/{id}` | público | Detalle de una misión |
| POST | `/missions` | token | Publica una misión |
| POST | `/missions/{id}/accept` | token (cualquiera menos quien la publicó) | Aceptar |
| POST | `/missions/{id}/cancel-acceptance` | token (el Bro) | Echarse atrás antes de la hora límite |
| POST | `/missions/{id}/start` | token (el Bro) | Empezar |
| POST | `/missions/{id}/finish` | token (el Bro) | Marcar como hecha |
| POST | `/missions/{id}/confirm` | token (quien la publicó) | Confirmar y completar |

Las rutas con token necesitan la cabecera `Authorization: Bearer <token>`.

## Cómo arrancarlo

1. **PostgreSQL** con una base de datos llamada `filmabro_backend`:
   ```bash
   createdb filmabro_backend
   ```
   Ajusta `spring.datasource.username` en `src/main/resources/application.yml` a tu usuario de Postgres.

2. **Clave secreta de los tokens.** No está en el código: se lee de `FILMABRO_JWT_SECRET`. Crea un archivo `.env` en la raíz del proyecto (está en `.gitignore`):
   ```bash
   echo "FILMABRO_JWT_SECRET=$(openssl rand -hex 32)" > .env
   ```

3. **Arranca** `FilmabroBackendApplication` desde IntelliJ (o con `mvn spring-boot:run`). Escucha en `http://localhost:8080`. Hibernate crea las tablas al arrancar (`ddl-auto: update`).

4. *(Opcional)* Misiones de ejemplo en la zona de Tarragona:
   ```bash
   psql filmabro_backend -f db/seed-misiones-tarragona.sql
   ```

## Prueba rápida con curl

```bash
# Crear cuenta y entrar
curl -X POST localhost:8080/auth/register -H "Content-Type: application/json" \
  -d '{"email":"ane@test.com","password":"ane12345","displayName":"Ane"}'

curl -X POST localhost:8080/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ane@test.com","password":"ane12345"}'

# Usar el token
curl localhost:8080/auth/me -H "Authorization: Bearer <token>"
```

## Estructura

```
src/main/java/com/filmabro/backend/
├── auth/      registro, login, /auth/me (AuthController, DTOs)
├── config/    SecurityConfig: reglas de acceso, BCrypt, JWT encoder/decoder
├── mission/   entidad Mission, máquina de estados, MissionController
└── user/      entidad User, perfil público (UserController)
```

# Player Functionality

## 1. Overview

The Player functionality lets a client join an existing room with a nickname and retrieve the players associated with a room code. Each player is stored with a required nickname and a required relationship to one room. Joining is rejected if the room does not exist or is already at its configured capacity.

## 2. Classes

- **`Player`** — JPA entity stored in the `players` table. It has a generated ID, a non-null nickname, and a many-to-one relationship to `Room` through the `room_id` foreign key.
- **`PlayerRequest`** — request DTO containing `nickname` and `roomCode`. `@NotBlank` rejects either field when it is missing, empty, or whitespace-only.
- **`PlayerRepository`** — Spring Data JPA repository for players. `findByRoom_RoomCode` retrieves players associated with a room code.
- **`PlayerService`** — checks that a room exists and has capacity, creates and saves a player, and retrieves players by room code.
- **`PlayerController`** — exposes the join and player-list operations through HTTP endpoints and validates join requests.

## 3. Implementation

To join a room, the controller validates the request and passes it to `PlayerService`. The service looks up the room by its code. If no room is found, it throws `ResponseStatusException` with HTTP `404 Not Found`.

When a room exists, the service retrieves the players already associated with that room and counts them. If the count is greater than or equal to `Room.maxPlayers`, it throws HTTP `409 Conflict`. Otherwise, it creates a `Player`, sets the nickname from the request and associates the found room, then saves the player through `PlayerRepository`.

To retrieve players, the service delegates to `findByRoom_RoomCode`; the controller returns the resulting list. The lookup does not first check whether a room with that code exists.

### Database and Docker

The backend uses PostgreSQL 17 in a Docker container managed by Docker Compose. The connection settings are:

- **Host:** `localhost`
- **Port:** `5433` (mapped to PostgreSQL's container port `5432`)
- **Database:** `brainfart`
- **Username:** `postgres`
- **JDBC URL:** `jdbc:postgresql://localhost:5433/brainfart`

The password is read from the `DB_PASSWORD` environment variable. Start the database from the directory containing `docker-compose.yml` with `docker compose up -d`; stop it with `docker compose down`. Compose mounts the named volume `postgres_data` at PostgreSQL's data directory. The volume keeps database data when the container is stopped and started again. `docker compose down` removes the container and network but does not remove this named volume.

## 4. API Endpoints

| Method | Path | Purpose | Response |
|---|---|---|---|
| `POST` | `/api/players/join` | Joins a room using a JSON body containing `nickname` and `roomCode`. | `201 Created` with the saved `Player`; invalid required fields are rejected with `400 Bad Request`; a missing room gives `404 Not Found`; a full room gives `409 Conflict`. |
| `GET` | `/api/players/room/{roomCode}` | Retrieves players associated with the room code. | `200 OK` with a JSON list, which can be empty if there are no matching players. |

## 5. Testing

`PlayerServiceTests` uses JUnit 5 and Mockito mocks for `PlayerRepository` and `RoomRepository`. Its six tests check that a player can join an existing room, that the saved nickname and room association are correct, that a missing room gives `404` and is not saved, that player number eight is allowed, and that player number nine is rejected with `409` when the room capacity is eight.

These are service unit tests using mocked repositories; they do not exercise the HTTP endpoints or connect to PostgreSQL. No `PlayerControllerTests` class is present in the inspected test sources.

## 6. Limitations

- The capacity check reads the current player count before saving. Concurrent join requests can both observe an available seat and pass the check; the implementation does not make the count-and-save operation atomic.
- The GET endpoint does not distinguish an unknown room code from a room with no players; both can return an empty list with `200 OK`.
- There is no player controller test class in the current test sources, so HTTP status and JSON behavior for these endpoints are not directly tested.
- PostgreSQL is configured for local development and must be running in Docker for the application to connect. The database password must be available through `DB_PASSWORD`.
- The controller returns `Player` entities directly; no separate response DTO is implemented.

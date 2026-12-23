# Room Functionality

## 1. Overview

The Room functionality lets clients create rooms and retrieve rooms through a REST API. A room has a database ID, name, six-character room code, status, and maximum player capacity. New rooms start with status `WAITING` and a capacity of 8 players.

## 2. Classes

- **`Room`** — JPA entity stored in the `rooms` table. Its room code is required, limited to six characters, and marked unique in the database.
- **`RoomRequest`** — request DTO for room creation. It accepts a `roomName`; `@NotBlank` rejects a missing, empty, or whitespace-only name.
- **`RoomRepository`** — Spring Data JPA repository. It provides standard persistence operations and the methods `findByRoomCode` and `existsByRoomCode`.
- **`RoomService`** — contains room creation and retrieval logic. It generates room codes, sets defaults, and delegates persistence and lookup to the repository.
- **`RoomController`** — exposes the room service through HTTP endpoints and validates creation requests.

## 3. Implementation

For room creation, the controller validates the incoming `RoomRequest` and passes it to `RoomService`. The service trims the room name, sets the initial status to `WAITING`, sets the maximum capacity to 8, and saves the room through `RoomRepository`.

The service generates a six-character code by choosing one character at a time with `SecureRandom` from `ABCDEFGHJKLMNPQRSTUVWXYZ23456789`. This alphabet omits easily confused characters such as `I`, `O`, `0`, and `1`. Before using a candidate, the service calls `existsByRoomCode`. If the code already exists, it generates another and checks again. The entity also marks the database column unique, providing a second safeguard against duplicate stored codes.

For retrieval, the service delegates listing to `findAll()` and lookup by code to `findByRoomCode()`. The latter returns an `Optional`, allowing the controller to distinguish a found room from a missing one.

## 4. API Endpoints

| Method | Path | Purpose | Response |
|---|---|---|---|
| `POST` | `/api/rooms` | Creates a room from a JSON body containing `roomName`. | `201 Created` with the created `Room`; invalid blank names are rejected with `400 Bad Request`. |
| `GET` | `/api/rooms` | Retrieves all rooms. | `200 OK` with a JSON array. |
| `GET` | `/api/rooms/{roomCode}` | Retrieves a room by its code. | `200 OK` with the room, or `404 Not Found` if no room matches. |

## 5. Testing

The Room tests use the configured H2 database. The service tests run through Spring and verify room defaults, name trimming, code format and distinct codes, room lookup, and listing saved rooms. The controller tests use MockMvc to verify room creation responses, request validation, listing, and the not-found response.

## 6. Limitations

- The current application configuration uses an in-memory H2 database (`jdbc:h2:mem:brainfart`), so room data is not durable across application restarts. A PostgreSQL driver is present, but PostgreSQL is not configured in the inspected application properties.
- Code uniqueness is checked before saving and is also protected by a database unique constraint. If two concurrent requests happen to generate the same available code, the database prevents a duplicate, but the service does not retry after a save-time uniqueness conflict.
- The API currently supports only room creation and retrieval. It has no room update or deletion endpoint.
- The controller returns the `Room` entity directly; no separate response DTO is implemented.

# Game Functionality

## 1. Overview

`Game` represents one match played in a `Room`. It is separate from `Room` because the same room can be used to start multiple matches. Each match has its own question progress and status, while its players and their match-specific data are represented by `GamePlayer` records.

## 2. Classes

- **`Game`** — JPA entity stored in the `games` table. Its fields are:
  - `id` — generated identifier for this match, using JPA's `GenerationType.AUTO` strategy.
  - `currentQuestionNumber` — the current question number; `GameService` initializes it to `1`.
  - `totalQuestions` — the number of questions for the match; `GameService` initializes it to `10`.
  - `status` — the match status; `GameService` initializes it to `ACTIVE`.
  - `room` — the room where the match takes place.
- **`GameRepository`** — extends `JpaRepository<Game, Long>` and provides standard persistence operations, including saving a game.
- **`GameService`** — finds the room, creates and saves a game, then creates a `GamePlayer` for each player currently in that room.
- **Related classes:** `Room` identifies the room, `Player` identifies a player in that room, and `GamePlayer` connects a player to this particular match.

The relationship from `Game` to `Room` uses `@ManyToOne` and the non-null `room_id` join column. This allows multiple `Game` records to refer to the same `Room`.

## 3. Implementation

`GameService.startGame(roomCode)` works in these steps:

1. It looks up the room with `RoomRepository.findByRoomCode(roomCode)`. If no room is found, it throws `RuntimeException("Room not found")`.
2. It creates a new `Game` and associates it with the found room.
3. It sets `currentQuestionNumber` to `1`, `totalQuestions` to `10`, and `status` to `ACTIVE`.
4. It saves the `Game` through `GameRepository`.
5. It gets the players for the room using `PlayerRepository.findByRoom(room)`.
6. For each player, it creates a `GamePlayer`, connects it to the saved game and that player, and saves it through `GamePlayerRepository`.

The game is saved before its `GamePlayer` records because each record has a required `game_id` relationship. Saving the game first lets JPA assign the game its generated ID before the service saves records that refer to it.

Every call to `startGame()` creates a new `Game`; it does not look for or reuse a previous game for that room. For example, calling it three times for one room creates three separate match records. Each call also creates new `GamePlayer` records for the room's current players. The method does not delete or update records from earlier matches.

### Database and Docker

The backend uses PostgreSQL 17 in Docker Compose. The application connects to `jdbc:postgresql://localhost:5433/brainfart` as user `postgres`; the password is read from `DB_PASSWORD`. Start the database with `docker compose up -d` and stop it with `docker compose down`. The named volume `postgres_data` retains database data across container stops.

## 4. API Endpoints

There is currently no Game controller or HTTP endpoint for starting or retrieving a game. `startGame()` is implemented in the service layer, but is not exposed as a REST endpoint in the inspected backend.

## 5. Testing

`GameServiceTests` uses JUnit 5 and Mockito mocks for all four repositories, so the tests do not connect to PostgreSQL. The four tests verify that:

- a game is saved with the correct room and initial values;
- a missing room causes an exception and no game is saved;
- each room player receives a saved `GamePlayer` connected to the right game and player, with score `0` and status `ACTIVE`;
- a room with no players still gets a saved game and no `GamePlayer` records.

Verified with `./mvnw -Dtest=GameServiceTests test`: 4 tests passed, with 0 failures and 0 errors.

## 6. Limitations

- There is no Game REST endpoint or controller in the current implementation.
- `startGame()` does not check whether that room already has an active game, so calling it again creates another game.
- Question progression, game completion, and score updates are not implemented here; the service only sets the initial game values.
- `startGame()` has no service-level transaction annotation. If saving a `GamePlayer` fails partway through the loop, the game and any earlier participant records may already have been saved.

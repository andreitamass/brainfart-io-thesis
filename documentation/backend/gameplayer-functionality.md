# GamePlayer Functionality

## 1. Overview

`GamePlayer` represents one player's participation in one specific game. A separate entity is needed because the same `Player` can take part in several games, and each participation needs its own game link, score, and status.

## 2. Classes

- **`GamePlayer`** — JPA entity stored in the `gameplayers` table. Its fields are:
  - `id` — generated identifier for this participation record.
  - `score` — this player's score in this game. It starts at `0`.
  - `status` — this player's status in this game. It starts at `ACTIVE`.
  - `game` — the specific match, stored through the non-null `game_id` join column.
  - `player` — the player taking part, stored through the non-null `player_id` join column.
- **`GamePlayerRepository`** — extends `JpaRepository<GamePlayer, Long>` for standard persistence operations. Its `findByGame_Id(Long gameId)` method retrieves participation records whose related game's ID matches the given value.
- **`GameService`** — creates and saves one `GamePlayer` for each player in a room when a game starts.
- **Related classes:** `Game` represents the match and `Player` represents the player independently of a particular match.

Both relationships from `GamePlayer` use `@ManyToOne`: many participation records can refer to the same `Game`, and many can refer to the same `Player`. Each individual `GamePlayer` row refers to one game and one player. This is how the code represents a many-to-many relationship with extra per-match information such as score and status.

## 3. Implementation

When `GameService.startGame()` loops through the players in a room, it creates each participation record like this:

```java
GamePlayer gamePlayer = new GamePlayer();
gamePlayer.setGame(game);
gamePlayer.setPlayer(player);
gamePlayerRepository.save(gamePlayer);
```

The `GamePlayer` field initializers set `score` to `0` and `status` to `ACTIVE`. The service then connects the record to the current game and current player and saves it. A new record is created for each player; the `Player` record itself is reused.

For example, suppose Alex has Player ID `42` and is in one room. If that room starts three games, the service creates three separate participation records:

| Participation record | Game | Player | Initial score | Initial status |
|---|---|---|---:|---|
| GamePlayer A | Game 1 | Alex (Player 42) | 0 | `ACTIVE` |
| GamePlayer B | Game 2 | Alex (Player 42) | 0 | `ACTIVE` |
| GamePlayer C | Game 3 | Alex (Player 42) | 0 | `ACTIVE` |

The IDs and labels in this example are illustrative. Each row has its own `game_id`, while all three can use the same `player_id`. Therefore, each match has a separate place to store Alex's score and status. The current implementation initializes each score to zero; it does not yet update scores during gameplay.

Starting another game creates new `GamePlayer` records and does not delete or overwrite earlier records. This allows earlier match data to remain in the database, although no match-history endpoint is currently implemented.

### Database and Docker

The backend uses PostgreSQL 17 in Docker Compose. The application connects to `jdbc:postgresql://localhost:5433/brainfart` as user `postgres`; the password is read from `DB_PASSWORD`. Start the database with `docker compose up -d` and stop it with `docker compose down`. The named volume `postgres_data` retains database data across container stops.

## 4. API Endpoints

There is currently no GamePlayer controller or HTTP endpoint for creating or retrieving `GamePlayer` records directly. `GameService` creates these records when a game starts. `findByGame_Id()` exists in the repository, but no current controller or service method calls it.

## 5. Testing

There is no dedicated `GamePlayerTests` class. `GameServiceTests.startGameCreatesAndSavesActiveGamePlayersForEveryRoomPlayer` verifies that two players each receive a saved participation record linked to the saved game and the correct player, with score `0` and status `ACTIVE`. `startGameSavesGameWithoutGamePlayersWhenRoomHasNoPlayers` verifies that an empty room produces no participation records.

Verified with `./mvnw -Dtest=GameServiceTests test`: 4 tests passed, with 0 failures and 0 errors. These Mockito unit tests do not connect to PostgreSQL.

## 6. Limitations

- There is no separate GamePlayer service or controller; creation is handled by `GameService`.
- `findByGame_Id()` is available in the repository but is not currently used by a controller or service method.
- Scores and participation statuses are initialized but no gameplay logic updates them or finishes a participation.
- `GameService.startGame()` has no service-level transaction annotation. A failure while saving several participants could leave a game with only some `GamePlayer` records saved.

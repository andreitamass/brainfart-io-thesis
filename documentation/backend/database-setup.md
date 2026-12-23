# Database Setup – PostgreSQL

## 1. Overview

The Brain Fart backend uses PostgreSQL as its relational database. It stores application data such as rooms and players persistently, so the data remains available after the application stops.

## 2. Database Configuration

The local development configuration uses:

- **Database:** `brainfart`
- **Database management system:** PostgreSQL
- **PostgreSQL version:** 17.1
- **Schema:** `public`
- **Port:** `5432`

The connection is configured in `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/brainfart
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
```

`DB_PASSWORD` is supplied as an environment variable in the IntelliJ Run Configuration instead of being stored in the properties file.

## 3. Database Tables

The application currently defines two main tables:

### `rooms`

Stores created game rooms. Its entity defines these fields:

- `id` — generated room identifier.
- `room_name` — room name.
- `room_code` — unique code used to join the room.
- `status` — room status.
- `max_players` — maximum room capacity.

### `players`

Stores players who have joined rooms. Its entity defines:

- `id` — generated player identifier.
- `nickname` — player's nickname.
- `room_id` — non-null foreign key to the associated room.

The JPA relationship is many-to-one: multiple players can refer to the same room.

Hibernate updates the schema automatically because `spring.jpa.hibernate.ddl-auto` is set to `update`.

## 4. Database Testing

The PostgreSQL connection was tested by starting the Spring Boot application and checking the connection in the application logs. A room was created through Postman and checked in the `rooms` table. A player named `Rolf` was also created and linked to the room with ID `1` through `room_id`.

These checks confirmed that the backend connected to PostgreSQL, stored room and player data, and persisted the player-to-room relationship.

## 5. Current Limitations

- PostgreSQL currently runs locally during development.
- Database credentials are configured locally through environment variables.
- Hibernate updates the schema automatically. This is the current development setup; no separate schema migration workflow is documented here.

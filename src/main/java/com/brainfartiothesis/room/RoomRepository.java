package com.brainfartiothesis.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

//Interface that communicates with database

public interface RoomRepository extends JpaRepository<Room, Long> { //JPA gives ut database functions without any writing SQL

    Optional<Room> findByRoomCode(String roomCode); //We can search for a roomCode, but also for a room that does not exist (Optional)

    boolean existsByRoomCode(String roomCode);
}

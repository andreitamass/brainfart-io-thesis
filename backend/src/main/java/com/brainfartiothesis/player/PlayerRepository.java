package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> { //Repository to work with Player entity and datatype Long where player id is

    List<Player> findByRoom_RoomCode(String roomCode); //Searches by players room relation in database

    List<Player> findByRoom(Room room); //Searches players by room object

}

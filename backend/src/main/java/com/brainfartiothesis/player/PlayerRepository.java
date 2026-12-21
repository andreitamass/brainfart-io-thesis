package com.brainfartiothesis.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> { //Repository to work with Player entity and datatype Long where player id is

    List<Player> findByRoom_RoomCode(String roomCode); //Searches by players room relation in database

}

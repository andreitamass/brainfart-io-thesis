package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {

    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    public PlayerService(PlayerRepository playerRepository, RoomRepository roomRepository) { //Constructor which gets and saves player and finds and gets room
        this.playerRepository = playerRepository;
        this.roomRepository = roomRepository;
    }

    //Method to join room
    public Player joinRoom(PlayerRequest request) {

        //Get room code from PlayerRequest, send it to RoomRepository and search it in database, result is saved in room
        Optional<Room> room = roomRepository.findByRoomCode(request.getRoomCode());

        if (room.isEmpty()) { //If no room is found, player is not made
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");//Throws conflict 404 exception
        }

        Room foundRoom = room.get(); //get Room object from database

        //Capacity control
        //Risk for race condition
        List<Player> players = playerRepository.findByRoom_RoomCode(request.getRoomCode()); //Gets players to a room

        int playerCount = players.size(); //Counts players

        if (playerCount >= foundRoom.getMaxPlayers()) { //Controls if room is full
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room is full!"); //Throws conflict 409 exception
        }


        Player player = new Player(); //Datatype Player, player variable, new Player-object

        player.setNickname(request.getNickname()); //Gets nickname from request, and sets it on player-object

        player.setRoom(foundRoom); //Connect player-object to room-object

        return playerRepository.save(player); //Saves player object in database
        //If player leaves room before inserting nickname, player will NOT be saved in database
    }

    public List<Player> getPlayersByRoomCode(String roomCode) { //Method that returns all players connected to one room
        return playerRepository.findByRoom_RoomCode(roomCode);
    }


}

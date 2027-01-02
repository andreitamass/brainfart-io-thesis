package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import com.brainfartiothesis.room.RoomWebSocketService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {

    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final RoomWebSocketService roomWebSocketService;

    public PlayerService(PlayerRepository playerRepository, RoomRepository roomRepository, RoomWebSocketService roomWebSocketService) { //Constructor which gets and saves player and finds and gets room
        this.playerRepository = playerRepository;
        this.roomRepository = roomRepository;
        this.roomWebSocketService = roomWebSocketService;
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

        Player savedPlayer = playerRepository.save(player); //Saves player object in database

        PlayerJoinedMessage message = new PlayerJoinedMessage( //Makes new object of PJM
                savedPlayer.getId(), //Gets player id
                savedPlayer.getNickname() //Gets nickname
        );

        roomWebSocketService.sendPlayerJoined(request.getRoomCode(), message); //Sends websocket message

        return savedPlayer; //Returns the saved player

        //If player leaves room before inserting nickname, player will NOT be saved in database
    }

    public List<Player> getPlayersByRoomCode(String roomCode) { //Method that returns all players connected to one room
        return playerRepository.findByRoom_RoomCode(roomCode);
    }


}

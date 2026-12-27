package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.player.PlayerRepository;
import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import org.springframework.stereotype.Service;

@Service //Service
public class GameService {

    private final GameRepository gameRepository; //Handles match
    private final RoomRepository roomRepository; //Finds room
    private final GamePlayerRepository gamePlayerRepository; //Handles players in specific match
    private final PlayerRepository playerRepository; //Handles players

    //Constructor injection
    public GameService(GameRepository gameRepository, RoomRepository roomRepository, GamePlayerRepository gamePlayerRepository,  PlayerRepository playerRepository) {
        this.gameRepository = gameRepository;
        this.roomRepository = roomRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.playerRepository = playerRepository;
    }

    public void startGame(String roomCode) { //Method for starting game

        Room room = roomRepository.findByRoomCode(roomCode) //Gets room from roomCode
                .orElseThrow(() -> new RuntimeException("Room not found"));

        Game game = new  Game(); //Creates match object

        game.setRoom(room); //Connects match to room we got above

        game.setCurrentQuestionNumber(1); //set current question to 1 at start of game
        game.setTotalQuestions(10); //sets total of 10 questions in one game
        game.setStatus("ACTIVE"); //sets status of game to Active

        gameRepository.save(game); //Saves match in database

    }







}

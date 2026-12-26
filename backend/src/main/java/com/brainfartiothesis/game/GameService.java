package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.room.RoomRepository;
import org.springframework.stereotype.Service;

@Service //Service
public class GameService {

    private final GameRepository gameRepository; //Handles match
    private final RoomRepository roomRepository; //Finds room
    private final GamePlayerRepository gamePlayerRepository; //Handles players in specific match

    //Constructor injection
    public GameService(GameRepository gameRepository, RoomRepository roomRepository, GamePlayerRepository gamePlayerRepository) {
        this.gameRepository = gameRepository;
        this.roomRepository = roomRepository;
        this.gamePlayerRepository = gamePlayerRepository;
    }


}

package com.brainfartiothesis.player;

import com.brainfartiothesis.room.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    public PlayerService(PlayerRepository playerRepository, RoomRepository roomRepository) { //Constructor which gets and saves player and finds and gets room
        this.playerRepository = playerRepository;
        this.roomRepository = roomRepository;
    }
}

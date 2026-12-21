package com.brainfartiothesis.player;

import com.brainfartiothesis.room.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;
    private final RoomService roomService;

    public PlayerController(PlayerService playerService, RoomService roomService) {
        this.playerService = playerService;
        this.roomService = roomService;
    }

    @PostMapping("/join")
    public ResponseEntity<Player> joinRoom(@Valid @RequestBody PlayerRequest request) {
        Player player = playerService.joinRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(player);

    }

    @GetMapping("/room/{roomCode}")
    public ResponseEntity<List<Player>> getPlayersByRoomCode(@PathVariable String roomCode) { //Controller to search after players to specific room
        return ResponseEntity.ok(playerService.getPlayersByRoomCode(roomCode)); //Sends status 200 OK

    }

}

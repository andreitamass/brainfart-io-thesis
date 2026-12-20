package com.brainfartiothesis.player;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping("/join")
    public ResponseEntity<Player> joinRoom(@Valid @RequestBody PlayerRequest request) {
        Player player = playerService.joinRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(player);

    }

}

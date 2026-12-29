package com.brainfartiothesis.game;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/start/{roomCode}") //POST-endpoint
    public ResponseEntity<Void> startGame(@PathVariable String roomCode) { //Gets room code from URL
        gameService.startGame(roomCode); //Starts match
        return ResponseEntity.status(HttpStatus.CREATED).build(); //HTTP 201 OK
    }

    @GetMapping("/{gameId}") //GET-endpoint
    public ResponseEntity<Game> getGame(@PathVariable Long gameId) { //Gets match ID from URL
        Game game = gameService.getGame(gameId); //Gets match from database with gameService, Game game saves match in variable
        return ResponseEntity.ok(game); //returns match with HTTP 200 OK
    }


}

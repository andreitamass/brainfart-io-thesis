package com.brainfartiothesis.game;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameTimerService {

    private final GameRepository gameRepository;
    private final GameService gameService;

    public GameTimerService(GameRepository gameRepository, GameService gameService) {
        this.gameRepository = gameRepository;
        this.gameService = gameService;
    }

    @Scheduled(fixedRate = 500) //Method runs automatic at a 500 fixed rate
    public void checkGameTimers() { //Method

        List<Game> games = gameRepository.findByStatus("ACTIVE"); //Finds all matches in database with active status and saves them in games variable

        for (Game currentGame : games) {
            if(currentGame.isQuestionTimeUp()) { //Checks if time is up
                gameService.nextQuestion(currentGame.getId());
            }
        }

    }

}

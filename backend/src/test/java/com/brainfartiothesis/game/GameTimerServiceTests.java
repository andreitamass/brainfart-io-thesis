package com.brainfartiothesis.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameTimerServiceTests {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GameService gameService;

    @InjectMocks
    private GameTimerService gameTimerService;

    @Test
    void checkGameTimersFetchesActiveGamesFromRepository() {
        when(gameRepository.findByStatus("ACTIVE")).thenReturn(List.of());

        gameTimerService.checkGameTimers();

        verify(gameRepository).findByStatus("ACTIVE");
    }

    @Test
    void checkGameTimersAdvancesGameWhenQuestionTimeIsUp() {
        Long gameId = 1L;
        Game game = expiredGame(gameId);
        when(gameRepository.findByStatus("ACTIVE")).thenReturn(List.of(game));

        gameTimerService.checkGameTimers();

        verify(gameService).nextQuestion(gameId);
    }

    @Test
    void checkGameTimersDoesNotAdvanceGameWhenQuestionTimeIsNotUp() {
        Game game = activeGame(1L, false);
        when(gameRepository.findByStatus("ACTIVE")).thenReturn(List.of(game));

        gameTimerService.checkGameTimers();

        verify(gameService, never()).nextQuestion(1L);
    }

    @Test
    void checkGameTimersAdvancesOnlyExpiredGamesWhenSeveralAreActive() {
        Long expiredGameId = 1L;
        Long runningGameId = 2L;
        Game expiredGame = expiredGame(expiredGameId);
        Game runningGame = activeGame(runningGameId, false);
        when(gameRepository.findByStatus("ACTIVE")).thenReturn(List.of(expiredGame, runningGame));

        gameTimerService.checkGameTimers();

        verify(gameService).nextQuestion(expiredGameId);
        verify(gameService, never()).nextQuestion(runningGameId);
    }

    @Test
    void checkGameTimersDoesNotProcessGamesWhenThereAreNoActiveGames() {
        when(gameRepository.findByStatus("ACTIVE")).thenReturn(List.of());

        gameTimerService.checkGameTimers();

        verify(gameRepository).findByStatus("ACTIVE");
        verify(gameService, never()).nextQuestion(org.mockito.ArgumentMatchers.anyLong());
    }

    private Game expiredGame(Long gameId) {
        return activeGame(gameId, true);
    }

    private Game activeGame(Long gameId, boolean timeIsUp) {
        Game game = org.mockito.Mockito.mock(Game.class);
        if (timeIsUp) {
            when(game.getId()).thenReturn(gameId);
        }
        when(game.isQuestionTimeUp()).thenReturn(timeIsUp);
        return game;
    }
}

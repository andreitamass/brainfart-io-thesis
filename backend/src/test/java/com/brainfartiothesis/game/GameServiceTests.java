package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.player.Player;
import com.brainfartiothesis.player.PlayerRepository;
import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GameServiceTests {

    //Mocks repositories
    @Mock
    private GameRepository gameRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks //Creates GameService and injects mocks
    private GameService gameService;

    @Test
    void startGameSavesGameWithRoomAndInitialValues() { //Tests that match is saved, right room is connected to match and that there is 1 question at start, 10 total questions and status active
        Room room = new Room();
        when(roomRepository.findByRoomCode("ROOM01")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom(room)).thenReturn(List.of());

        gameService.startGame("ROOM01");

        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(gameCaptor.capture());

        Game savedGame = gameCaptor.getValue();
        assertSame(room, savedGame.getRoom());
        assertEquals(1, savedGame.getCurrentQuestionNumber());
        assertEquals(10, savedGame.getTotalQuestions());
        assertEquals("ACTIVE", savedGame.getStatus());
    }

    @Test
    void startGameThrowsWhenRoomDoesNotExist() { //Tests that if match does not exist, does not save match and exception is thrown
        when(roomRepository.findByRoomCode("MISSING")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> gameService.startGame("MISSING"));

        verify(gameRepository, never()).save(any(Game.class));
    }

    @Test
    void startGameCreatesAndSavesActiveGamePlayersForEveryRoomPlayer() { //Tests that two different players get different gamePlayers, both are connected to same match, both gamePlayers are connected to same match, start at 0 score
        Room room = new Room();
        Player firstPlayer = new Player();
        Player secondPlayer = new Player();
        when(roomRepository.findByRoomCode("ROOM01")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom(room)).thenReturn(List.of(firstPlayer, secondPlayer));

        gameService.startGame("ROOM01");

        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(gameCaptor.capture());
        Game savedGame = gameCaptor.getValue();

        ArgumentCaptor<GamePlayer> gamePlayerCaptor = ArgumentCaptor.forClass(GamePlayer.class);
        verify(gamePlayerRepository, times(2)).save(gamePlayerCaptor.capture());
        List<GamePlayer> savedGamePlayers = gamePlayerCaptor.getAllValues();

        assertEquals(2, savedGamePlayers.size());
        assertSame(savedGame, savedGamePlayers.get(0).getGame());
        assertSame(firstPlayer, savedGamePlayers.get(0).getPlayer());
        assertEquals(0, savedGamePlayers.get(0).getScore());
        assertEquals("ACTIVE", savedGamePlayers.get(0).getStatus());
        assertSame(savedGame, savedGamePlayers.get(1).getGame());
        assertSame(secondPlayer, savedGamePlayers.get(1).getPlayer());
        assertEquals(0, savedGamePlayers.get(1).getScore());
        assertEquals("ACTIVE", savedGamePlayers.get(1).getStatus());
    }

    @Test
    void startGameSavesGameWithoutGamePlayersWhenRoomHasNoPlayers() { //Tests that match is created even if there is no players, no gamePlayers created
        Room room = new Room();
        when(roomRepository.findByRoomCode("ROOM01")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom(room)).thenReturn(List.of());

        gameService.startGame("ROOM01");

        verify(gameRepository).save(any(Game.class));
        verify(gamePlayerRepository, never()).save(any(GamePlayer.class));
    }
}

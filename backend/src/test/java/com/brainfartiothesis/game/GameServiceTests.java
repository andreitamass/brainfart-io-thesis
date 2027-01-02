package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.player.Player;
import com.brainfartiothesis.player.PlayerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import com.brainfartiothesis.room.RoomWebSocketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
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
    private RoomWebSocketService roomWebSocketService;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks //Creates GameService and injects mocks
    private GameService gameService;

    @Test
    void startGameSavesGameWithRoomAndInitialValues() { //Tests that match is saved, right room is connected to match and that there is 1 question at start, 10 total questions and status active
        Room room = new Room();
        List<Question> questions = createQuestions();
        when(roomRepository.findByRoomCode("ROOM01")).thenReturn(Optional.of(room));
        when(questionRepository.findRandomQuestions()).thenReturn(questions);
        when(playerRepository.findByRoom(room)).thenReturn(List.of());

        gameService.startGame("ROOM01");

        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(gameCaptor.capture());

        Game savedGame = gameCaptor.getValue();
        assertSame(room, savedGame.getRoom());
        assertSame(questions, savedGame.getQuestions());
        assertEquals(10, savedGame.getQuestions().size());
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
        when(questionRepository.findRandomQuestions()).thenReturn(createQuestions());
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
        when(questionRepository.findRandomQuestions()).thenReturn(createQuestions());
        when(playerRepository.findByRoom(room)).thenReturn(List.of());

        gameService.startGame("ROOM01");

        verify(gameRepository).save(any(Game.class));
        verify(gamePlayerRepository, never()).save(any(GamePlayer.class));
    }

    @Test
    void nextQuestionIncrementsQuestionNumber() {
        Long gameId = 1L;
        Game game = createGame(gameId, 1, 10, "ACTIVE");
        game.setQuestions(createQuestions());
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(gameRepository.save(game)).thenReturn(game);

        gameService.nextQuestion(gameId);

        assertEquals(2, game.getCurrentQuestionNumber());
        verify(gameRepository).findById(gameId);
    }

    @Test
    void nextQuestionResetsPlayerAnswers() {
        Long gameId = 1L;
        Game game = createGame(gameId, 1, 10, "ACTIVE");
        game.setQuestions(createQuestions());
        GamePlayer firstPlayer = new GamePlayer();
        firstPlayer.setAnsweredCorrectly(true);
        firstPlayer.setSubmittedAnswer("First answer");
        GamePlayer secondPlayer = new GamePlayer();
        secondPlayer.setAnsweredCorrectly(true);
        secondPlayer.setSubmittedAnswer("Second answer");
        List<GamePlayer> gamePlayers = List.of(firstPlayer, secondPlayer);
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(gamePlayerRepository.findByGame_Id(gameId)).thenReturn(gamePlayers);
        when(gameRepository.save(game)).thenReturn(game);

        gameService.nextQuestion(gameId);

        assertFalse(firstPlayer.isAnsweredCorrectly());
        assertFalse(secondPlayer.isAnsweredCorrectly());
        assertNull(firstPlayer.getSubmittedAnswer());
        assertNull(secondPlayer.getSubmittedAnswer());
        verify(gamePlayerRepository).findByGame_Id(gameId);
        verify(gamePlayerRepository).saveAll(gamePlayers);
    }

    @Test
    void nextQuestionBroadcastsStartedMessageAndResetsPlayerAnswers() {
        Long gameId = 1L;
        Game game = createGame(gameId, 1, 10, "ACTIVE");
        game.setQuestions(createQuestions());

        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setAnsweredCorrectly(true);
        gamePlayer.setSubmittedAnswer("Old answer");
        List<GamePlayer> gamePlayers = List.of(gamePlayer);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(gamePlayerRepository.findByGame_Id(gameId)).thenReturn(gamePlayers);
        when(gameRepository.save(game)).thenReturn(game);

        gameService.nextQuestion(gameId);

        assertEquals(2, game.getCurrentQuestionNumber());
        assertFalse(gamePlayer.isAnsweredCorrectly());
        assertNull(gamePlayer.getSubmittedAnswer());

        ArgumentCaptor<QuestionStartedMessage> messageCaptor =
                ArgumentCaptor.forClass(QuestionStartedMessage.class);
        verify(roomWebSocketService).sendQuestionStarted(eq(gameId), messageCaptor.capture());

        QuestionStartedMessage message = messageCaptor.getValue();
        assertEquals(2L, message.getQuestionId());
        assertEquals("Question 2", message.getQuestionText());
        assertEquals(2, message.getQuestionNumber());
        assertEquals(20, message.getTimeLimit());
        verify(gamePlayerRepository).saveAll(gamePlayers);
    }

    @Test
    void nextQuestionFinishesGame() {
        Long gameId = 1L;
        Game game = createGame(gameId, 10, 10, "ACTIVE");
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(gameRepository.save(game)).thenReturn(game);

        gameService.nextQuestion(gameId);

        assertEquals("FINISHED", game.getStatus());
        assertEquals(10, game.getCurrentQuestionNumber());
        verify(gamePlayerRepository, never()).findByGame_Id(gameId);
        verify(gamePlayerRepository, never()).saveAll(anyList());
        verify(roomWebSocketService, never()).sendQuestionStarted(eq(gameId), any(QuestionStartedMessage.class));
    }

    @Test
    void nextQuestionThrowsWhenGameDoesNotExist() {
        Long gameId = 99L;
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> gameService.nextQuestion(gameId));

        verify(gameRepository).findById(gameId);
        verify(gamePlayerRepository, never()).findByGame_Id(gameId);
    }

    @Test
    void getGameScoreReturnsPlayersSortedByHighestScoreFirst() {
        Long gameId = 1L;

        GamePlayer firstPlayer = new GamePlayer();
        firstPlayer.setScore(300);

        Player player1 = new Player();
        player1.setNickname("Anna");

        firstPlayer.setPlayer(player1);

        GamePlayer secondPlayer = new GamePlayer();
        secondPlayer.setScore(900);

        Player player2 = new Player();
        player2.setNickname("Erik");

        secondPlayer.setPlayer(player2);

        GamePlayer thirdPlayer = new GamePlayer();
        thirdPlayer.setScore(500);

        Player player3 = new Player();
        player3.setNickname("Lisa");

        thirdPlayer.setPlayer(player3);

        List<GamePlayer> gamePlayers = new ArrayList<>(
                List.of(firstPlayer, secondPlayer, thirdPlayer)
        );

        when(gamePlayerRepository.findByGame_Id(gameId))
                .thenReturn(gamePlayers);

        List<LeaderboardEntry> result = gameService.getGameScore(gameId);

        assertEquals(900, result.get(0).getScore());
        assertEquals(500, result.get(1).getScore());
        assertEquals(300, result.get(2).getScore());

        assertEquals("Erik", result.get(0).getNickname());
        assertEquals("Lisa", result.get(1).getNickname());
        assertEquals("Anna", result.get(2).getNickname());

        verify(gamePlayerRepository).findByGame_Id(gameId);
    }

    @Test
    void getCurrentQuestionReturnsCurrentQuestionDetails() {
        Long gameId = 1L;
        Game game = createGame(gameId, 2, 10, "ACTIVE");
        game.setQuestions(createQuestions());
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

        CurrentQuestionResponse result = gameService.getCurrentQuestion(gameId);

        assertEquals("Question 2", result.getQuestionText());
        assertEquals("Test category", result.getCategory());
        assertEquals(2, result.getCurrentQuestionNumber());
        assertEquals("ACTIVE", result.getStatus());
        verify(gameRepository).findById(gameId);
    }

    @Test
    void getCurrentQuestionThrowsNotFoundWhenGameDoesNotExist() {
        Long gameId = 99L;
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> gameService.getCurrentQuestion(gameId)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        verify(gameRepository).findById(gameId);
    }

    @Test
    void getCurrentQuestionThrowsNotFoundWhenGameHasNoCurrentQuestion() {
        Long gameId = 1L;
        Game game = createGame(gameId, 1, 10, "ACTIVE");
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> gameService.getCurrentQuestion(gameId)
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
    }

    private Game createGame(Long gameId, int currentQuestionNumber, int totalQuestions, String status) {
        Game game = new Game();
        game.setId(gameId);
        game.setCurrentQuestionNumber(currentQuestionNumber);
        game.setTotalQuestions(totalQuestions);
        game.setStatus(status);
        return game;
    }

    private List<Question> createQuestions() {
        List<Question> questions = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Question question = new Question();
            question.setId((long) i);
            question.setId((long) i);
            question.setQuestionText("Question " + i);
            question.setCategory("Test category");
            questions.add(question);
        }
        return questions;
    }
}

package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.player.Player;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.room.Room;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@ActiveProfiles("test")
class GameControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void startGameReturns201CreatedAndPassesRoomCodeToService() throws Exception { //Tests that match starts and returns 201 OK, and that controller sends right roomcode to GameService
        String roomCode = "ABC123";

        mockMvc.perform(post("/api/game/start/{roomCode}", roomCode))
                .andExpect(status().isCreated());

        verify(gameService).startGame(roomCode);
    }

    @Test
    void getGameReturnsGameDetailsAndPassesGameIdToService() throws Exception { //Test to get Game
        Long gameId = 42L;
        Room room = new Room();
        room.setId(7L);
        room.setRoomName("Friday Trivia");
        room.setRoomCode("ABC123");
        room.setStatus("PLAYING");
        room.setMaxPlayers(8);

        Game game = new Game();
        game.setId(gameId);
        game.setCurrentQuestionNumber(3);
        game.setTotalQuestions(10);
        game.setStatus("ACTIVE");
        game.setQuestionStartedAt(LocalDateTime.now());
        game.setQuestions(List.of(
                createQuestion("First question"),
                createQuestion("Second question"),
                createQuestion("Third question")
        ));
        game.setRoom(room);
        when(gameService.getGame(gameId)).thenReturn(game);

        mockMvc.perform(get("/api/game/{gameId}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(gameId))
                .andExpect(jsonPath("$.currentQuestionNumber").value(3))
                .andExpect(jsonPath("$.totalQuestions").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.room.roomCode").value("ABC123"))
                .andExpect(jsonPath("$.room.roomName").value("Friday Trivia"));

        verify(gameService).getGame(gameId);
    }

    @Test
    void getGameResultsReturnsParticipationAndScoreAndPassesGameIdToService() throws Exception { //Test to get match result, and that gameservice returns list with players
        Long gameId = 42L;
        Game game = new Game();
        game.setId(gameId);
        game.setCurrentQuestionNumber(1);
        game.setTotalQuestions(1);
        game.setStatus("ACTIVE");
        game.setQuestionStartedAt(LocalDateTime.now());
        game.setQuestions(List.of(createQuestion("Name a capital city")));

        Player player = new Player();
        player.setId(15L);
        player.setNickname("Alex");

        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setId(23L);
        gamePlayer.setGame(game);
        gamePlayer.setPlayer(player);
        gamePlayer.setScore(125);
        gamePlayer.setStatus("ACTIVE");
        when(gameService.getGameScore(gameId)).thenReturn(List.of(gamePlayer));

        mockMvc.perform(get("/api/game/{gameId}/results", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(23))
                .andExpect(jsonPath("$[0].score").value(125))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].game.id").value(gameId))
                .andExpect(jsonPath("$[0].player.id").value(15))
                .andExpect(jsonPath("$[0].player.nickname").value("Alex"));

        verify(gameService).getGameScore(gameId);
    }

    @Test
    void getCurrentQuestionReturnsQuestionWithoutAcceptedAnswers() throws Exception {
        Long gameId = 42L;
        CurrentQuestionResponse response = new CurrentQuestionResponse(
                "Name a capital city", "Geography", 2, "ACTIVE"
        );
        when(gameService.getCurrentQuestion(gameId)).thenReturn(response);

        mockMvc.perform(get("/api/game/{gameId}/current-question", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionText").value("Name a capital city"))
                .andExpect(jsonPath("$.category").value("Geography"))
                .andExpect(jsonPath("$.currentQuestionNumber").value(2))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.answers").doesNotExist())
                .andExpect(jsonPath("$.correctAnswer").doesNotExist());

        verify(gameService).getCurrentQuestion(gameId);
    }

    @Test
    void getCurrentQuestionReturns404WhenGameDoesNotExist() throws Exception {
        Long gameId = 404L;
        when(gameService.getCurrentQuestion(gameId))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));

        mockMvc.perform(get("/api/game/{gameId}/current-question", gameId))
                .andExpect(status().isNotFound());

        verify(gameService).getCurrentQuestion(gameId);
    }

    @Test
    void getCurrentQuestionReturns404WhenGameHasNoCurrentQuestion() throws Exception {
        Long gameId = 42L;
        when(gameService.getCurrentQuestion(gameId))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Current question not found"));

        mockMvc.perform(get("/api/game/{gameId}/current-question", gameId))
                .andExpect(status().isNotFound());

        verify(gameService).getCurrentQuestion(gameId);
    }

    private Question createQuestion(String questionText) {
        Question question = new Question();
        question.setQuestionText(questionText);
        question.setCategory("Geography");
        return question;
    }
}

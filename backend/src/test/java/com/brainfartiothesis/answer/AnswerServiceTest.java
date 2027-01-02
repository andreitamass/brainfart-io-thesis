package com.brainfartiothesis.answer;

import com.brainfartiothesis.game.Game;
import com.brainfartiothesis.game.GameRepository;
import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.player.Player;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.rarity.RarityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnswerServiceTest {

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private RarityService rarityService;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @Mock
    private GameRepository gameRepository;

    @Spy
    private AnswerValidationService answerValidationService = new AnswerValidationService();

    @InjectMocks
    private AnswerService answerService;

    @Test
    void getAnswersByQuestionIdReturnsAnswersForQuestion() {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        List<Answer> answers = List.of(
                createAnswer(1L, "Stockholm", question),
                createAnswer(2L, "Gothenburg", question)
        );
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(answers);

        List<Answer> result = answerService.getAnswersByQuestionId(questionId);

        assertEquals(answers, result);
        verify(answerRepository).findByQuestion_Id(questionId);
    }

    @Test
    void createAnswerSavesAnswerWithTextAndQuestionWhenQuestionExists() {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        Answer savedAnswer = createAnswer(1L, "Stockholm", question);
        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(answerRepository.save(any(Answer.class))).thenReturn(savedAnswer);

        Answer result = answerService.createAnswer(new AnswerRequest("Stockholm"), questionId);

        ArgumentCaptor<Answer> answerCaptor = ArgumentCaptor.forClass(Answer.class);
        verify(answerRepository).save(answerCaptor.capture());
        assertEquals("Stockholm", answerCaptor.getValue().getAnswerText());
        assertSame(question, answerCaptor.getValue().getQuestion());
        assertSame(savedAnswer, result);
    }

    @Test
    void createAnswerThrowsAndDoesNotSaveWhenQuestionDoesNotExist() {
        Long questionId = 99L;
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> answerService.createAnswer(new AnswerRequest("Stockholm"), questionId));

        assertEquals("Question not found", exception.getMessage());
        verify(answerRepository, never()).save(any(Answer.class));
    }

    @Test
    void submitAnswerSavesCorrectAnswerWithoutExposingAcceptedAnswer() {
        TestContext context = createTestContext();
        Answer acceptedAnswer = createAnswer(1L, "New York", context.question());
        stubActiveGameAndPlayer(context);
        when(answerRepository.findByQuestion_Id(context.question().getId()))
                .thenReturn(List.of(acceptedAnswer));

        when(rarityService.calculateScore(acceptedAnswer.getPopularityIndex()))
                .thenReturn(300);

        GameAnswerResult result = answerService.submitAnswer(
                new AnswerRequest("  NEW-YORK!  "), context.game().getId(), context.player().getId());

        assertTrue(result.isCorrect());
        assertEquals("Correct answer.", result.getMessage());
        assertEquals("NEW-YORK!", context.gamePlayer().getSubmittedAnswer());
        assertTrue(context.gamePlayer().isAnsweredCorrectly());
        verify(gamePlayerRepository).findByGame_IdAndPlayer_Id(context.game().getId(), context.player().getId());
        verify(gamePlayerRepository).save(context.gamePlayer());
        verify(answerRepository).findByQuestion_Id(context.question().getId());
    }

    @Test
    void submitAnswerSavesIncorrectAnswer() {
        TestContext context = createTestContext();
        Answer acceptedAnswer = createAnswer(1L, "Paris", context.question());
        stubActiveGameAndPlayer(context);
        when(answerRepository.findByQuestion_Id(context.question().getId()))
                .thenReturn(List.of(acceptedAnswer));

        GameAnswerResult result = answerService.submitAnswer(
                new AnswerRequest("London"), context.game().getId(), context.player().getId());

        assertFalse(result.isCorrect());
        assertEquals("London", context.gamePlayer().getSubmittedAnswer());
        assertFalse(context.gamePlayer().isAnsweredCorrectly());
        verify(gamePlayerRepository).save(context.gamePlayer());
    }

    @Test
    void submitAnswerReturnsIncorrectWhenNormalizationProducesEmptyText() {
        TestContext context = createTestContext();
        Answer acceptedAnswer = createAnswer(1L, "---", context.question());
        stubActiveGameAndPlayer(context);
        when(answerRepository.findByQuestion_Id(context.question().getId()))
                .thenReturn(List.of(acceptedAnswer));

        GameAnswerResult result = answerService.submitAnswer(
                new AnswerRequest("!!!"), context.game().getId(), context.player().getId());

        assertFalse(result.isCorrect());
        verify(gamePlayerRepository).save(context.gamePlayer());
    }

    @Test
    void submitAnswerThrowsNotFoundWhenGameDoesNotExist() {
        Long gameId = 404L;
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> answerService.submitAnswer(new AnswerRequest("Paris"), gameId, 20L));

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        verify(gamePlayerRepository, never()).findByGame_IdAndPlayer_Id(anyLong(), anyLong());
    }

    @Test
    void submitAnswerRejectsInactiveGame() {
        TestContext context = createTestContext();
        context.game().setStatus("FINISHED");
        when(gameRepository.findById(context.game().getId())).thenReturn(Optional.of(context.game()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> answerService.submitAnswer(
                        new AnswerRequest("Paris"), context.game().getId(), context.player().getId()));

        assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode().value());
        verify(gamePlayerRepository, never()).findByGame_IdAndPlayer_Id(anyLong(), anyLong());
    }

    @Test
    void submitAnswerRejectsPlayerWhoDoesNotBelongToGame() {
        TestContext context = createTestContext();
        when(gameRepository.findById(context.game().getId())).thenReturn(Optional.of(context.game()));
        when(gamePlayerRepository.findByGame_IdAndPlayer_Id(context.game().getId(), context.player().getId()))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> answerService.submitAnswer(
                        new AnswerRequest("Paris"), context.game().getId(), context.player().getId()));

        assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
        verify(answerRepository, never()).findByQuestion_Id(anyLong());
    }

    @Test
    void submitAnswerRejectsWhenQuestionTimeHasExpired() {
        TestContext context = createTestContext();
        context.game().setQuestionStartedAt(LocalDateTime.now().minusSeconds(21));
        when(gameRepository.findById(context.game().getId())).thenReturn(Optional.of(context.game()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> answerService.submitAnswer(
                        new AnswerRequest("Paris"), context.game().getId(), context.player().getId()));

        assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode().value());
        verify(gamePlayerRepository, never()).findByGame_IdAndPlayer_Id(anyLong(), anyLong());
    }

    @Test
    void submitAnswerRejectsPlayerWhoHasAlreadySubmittedAnAnswer() {
        TestContext context = createTestContext();
        context.gamePlayer().setSubmittedAnswer("London");
        stubActiveGameAndPlayer(context);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> answerService.submitAnswer(
                        new AnswerRequest("Paris"), context.game().getId(), context.player().getId()));

        assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode().value());
        verify(answerRepository, never()).findByQuestion_Id(anyLong());
        verify(gamePlayerRepository, never()).save(any(GamePlayer.class));
    }

    private void stubActiveGameAndPlayer(TestContext context) {
        when(gameRepository.findById(context.game().getId())).thenReturn(Optional.of(context.game()));
        when(gamePlayerRepository.findByGame_IdAndPlayer_Id(context.game().getId(), context.player().getId()))
                .thenReturn(Optional.of(context.gamePlayer()));
    }

    private TestContext createTestContext() {
        Question question = createQuestion(12L);
        Game game = new Game();
        game.setId(40L);
        game.setCurrentQuestionNumber(1);
        game.setTotalQuestions(10);
        game.setStatus("ACTIVE");
        game.setQuestionStartedAt(LocalDateTime.now().minusSeconds(1));
        game.setQuestions(List.of(question));

        Player player = new Player();
        player.setId(20L);

        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setGame(game);
        gamePlayer.setPlayer(player);

        return new TestContext(game, question, player, gamePlayer);
    }

    private Question createQuestion(Long id) {
        Question question = new Question();
        question.setId(id);
        question.setQuestionText("Name a capital city");
        question.setCategory("Geography");
        return question;
    }

    private Answer createAnswer(Long id, String answerText, Question question) {
        Answer answer = new Answer();
        answer.setId(id);
        answer.setAnswerText(answerText);
        answer.setQuestion(question);
        return answer;
    }

    private record TestContext(Game game, Question question, Player player, GamePlayer gamePlayer) {
    }
}

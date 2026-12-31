package com.brainfartiothesis.answer;

import com.brainfartiothesis.answer.*;
import com.brainfartiothesis.game.Game;
import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnswerServiceTest {

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private GamePlayerRepository gamePlayerRepository;

    @Spy
    private AnswerValidationService answerValidationService = new AnswerValidationService();

    @Mock
    private RarityService rarityService;

    @InjectMocks
    private AnswerService answerService;

    @Test
    void getAnswersByQuestionIdReturnsAnswersForQuestion() {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        Answer firstAnswer = createAnswer(1L, "Stockholm", question);
        Answer secondAnswer = createAnswer(2L, "Gothenburg", question);
        List<Answer> answers = List.of(firstAnswer, secondAnswer);

        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(answers);

        List<Answer> result = answerService.getAnswersByQuestionId(questionId);

        assertEquals(answers, result);
        verify(answerRepository).findByQuestion_Id(questionId);
    }

    @Test
    void createAnswerSavesAnswerWithTextAndQuestionWhenQuestionExists() {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        AnswerRequest request = new AnswerRequest("Stockholm");
        Answer savedAnswer = createAnswer(1L, "Stockholm", question);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(answerRepository.save(any(Answer.class))).thenReturn(savedAnswer);

        Answer result = answerService.createAnswer(request, questionId);

        ArgumentCaptor<Answer> answerCaptor = ArgumentCaptor.forClass(Answer.class);
        verify(answerRepository).save(answerCaptor.capture());

        Answer answerToSave = answerCaptor.getValue();

        assertEquals("Stockholm", answerToSave.getAnswerText());
        assertSame(question, answerToSave.getQuestion());
        assertSame(savedAnswer, result);

        verify(questionRepository).findById(questionId);
    }

    @Test
    void createAnswerThrowsAndDoesNotSaveWhenQuestionDoesNotExist() {
        Long questionId = 99L;
        AnswerRequest request = new AnswerRequest("Stockholm");

        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> answerService.createAnswer(request, questionId)
        );

        assertEquals("Question not found", exception.getMessage());
        verify(questionRepository).findById(questionId);
        verify(answerRepository, never()).save(any(Answer.class));
    }

    @Test
    void checkAnswerReturnsCorrectResultAndAwardsCalculatedPoints() {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        Question question = createQuestion(questionId);
        GamePlayer gamePlayer = createGamePlayer(gamePlayerId, question);

        Answer acceptedAnswer = createAnswer(1L, "Paris", question);
        acceptedAnswer.setPopularityIndex(80);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(gamePlayerRepository.findById(gamePlayerId)).thenReturn(Optional.of(gamePlayer));
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(List.of(acceptedAnswer));
        when(rarityService.calculateScore(80)).thenReturn(200);

        AnswerResult result = answerService.checkAnswer(
                new AnswerRequest("Paris"), questionId, gamePlayerId
        );

        assertTrue(result.isCorrect());
        assertEquals("Paris", result.getCorrectAnswer());
        assertEquals(200, result.getPointsAwarded());
        assertEquals("Correct answer! You earned 200 points.", result.getMessage());

        assertEquals(200, gamePlayer.getScore());
        assertTrue(gamePlayer.isAnsweredCorrectly());

        verify(gamePlayerRepository).save(gamePlayer);
        verify(questionRepository).findById(questionId);
        verify(answerRepository).findByQuestion_Id(questionId);
        verify(rarityService).calculateScore(80);
    }

    @Test
    void checkAnswerReturnsIncorrectResultWhenAnswerDoesNotMatch() {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        Question question = createQuestion(questionId);
        GamePlayer gamePlayer = createGamePlayer(gamePlayerId, question);

        Answer acceptedAnswer = createAnswer(1L, "Paris", question);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(gamePlayerRepository.findById(gamePlayerId)).thenReturn(Optional.of(gamePlayer));
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(List.of(acceptedAnswer));

        AnswerResult result = answerService.checkAnswer(
                new AnswerRequest("London"), questionId, gamePlayerId
        );

        assertFalse(result.isCorrect());
        assertNull(result.getCorrectAnswer());
        assertEquals(0, result.getPointsAwarded());

        verify(answerRepository).findByQuestion_Id(questionId);
        verify(rarityService, never()).calculateScore(anyInt());
        verify(gamePlayerRepository, never()).save(any(GamePlayer.class));
    }

    @Test
    void checkAnswerDoesNotMatchWhenPlayerAnswerIsEmpty() {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        Question question = createQuestion(questionId);
        GamePlayer gamePlayer = createGamePlayer(gamePlayerId, question);

        Answer emptyAcceptedAnswer = createAnswer(1L, "", question);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(gamePlayerRepository.findById(gamePlayerId)).thenReturn(Optional.of(gamePlayer));
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(List.of(emptyAcceptedAnswer));

        AnswerResult result = answerService.checkAnswer(
                new AnswerRequest(""), questionId, gamePlayerId
        );

        assertFalse(result.isCorrect());
        assertNull(result.getCorrectAnswer());
        assertEquals(0, result.getPointsAwarded());

        verify(answerRepository).findByQuestion_Id(questionId);
        verify(rarityService, never()).calculateScore(anyInt());
    }

    @Test
    void checkAnswerDoesNotMatchWhenPlayerAnswerNormalizesToEmpty() {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        Question question = createQuestion(questionId);
        GamePlayer gamePlayer = createGamePlayer(gamePlayerId, question);

        Answer emptyAcceptedAnswer = createAnswer(1L, "---", question);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(gamePlayerRepository.findById(gamePlayerId)).thenReturn(Optional.of(gamePlayer));
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(List.of(emptyAcceptedAnswer));

        AnswerResult result = answerService.checkAnswer(
                new AnswerRequest("!!!"), questionId, gamePlayerId
        );

        assertFalse(result.isCorrect());
        assertNull(result.getCorrectAnswer());
        assertEquals(0, result.getPointsAwarded());

        verify(answerRepository).findByQuestion_Id(questionId);
        verify(rarityService, never()).calculateScore(anyInt());
    }

    @Test
    void checkAnswerMatchesEvenWhenPlayerUsesDifferentCapitalization() {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        Question question = createQuestion(questionId);
        GamePlayer gamePlayer = createGamePlayer(gamePlayerId, question);

        Answer acceptedAnswer = createAnswer(1L, "Stockholm", question);
        acceptedAnswer.setPopularityIndex(60);

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(gamePlayerRepository.findById(gamePlayerId)).thenReturn(Optional.of(gamePlayer));
        when(answerRepository.findByQuestion_Id(questionId)).thenReturn(List.of(acceptedAnswer));
        when(rarityService.calculateScore(60)).thenReturn(300);

        AnswerResult result = answerService.checkAnswer(
                new AnswerRequest("STOCKHOLM"), questionId, gamePlayerId
        );

        assertTrue(result.isCorrect());
        assertEquals("Stockholm", result.getCorrectAnswer());
        assertEquals(300, result.getPointsAwarded());

        verify(answerRepository).findByQuestion_Id(questionId);
        verify(rarityService).calculateScore(60);
        verify(gamePlayerRepository).save(gamePlayer);
    }

    @Test
    void checkAnswerThrowsWhenQuestionDoesNotExist() {
        Long questionId = 99L;
        Long gamePlayerId = 15L;

        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> answerService.checkAnswer(
                        new AnswerRequest("Paris"), questionId, gamePlayerId
                )
        );

        assertEquals("Question not found", exception.getMessage());

        verify(questionRepository).findById(questionId);
        verify(gamePlayerRepository, never()).findById(gamePlayerId);
        verify(answerRepository, never()).findByQuestion_Id(questionId);
        verify(rarityService, never()).calculateScore(anyInt());
    }

    private GamePlayer createGamePlayer(Long id, Question question) {
        Game game = new Game();
        game.setQuestions(List.of(question));

        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setId(id);
        gamePlayer.setGame(game);

        return gamePlayer;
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
}


package com.brainfartiothesis.answer;

import com.brainfartiothesis.question.Question;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnswerController.class)
@ActiveProfiles("test")
class AnswerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnswerService answerService;

    @Test
    void getAnswersByQuestionIdReturns200AndAnswerList() throws Exception {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        Answer firstAnswer = createAnswer(1L, "Stockholm", question);
        Answer secondAnswer = createAnswer(2L, "Gothenburg", question);

        when(answerService.getAnswersByQuestionId(questionId))
                .thenReturn(List.of(firstAnswer, secondAnswer));

        mockMvc.perform(get("/api/answers/question/{questionId}", questionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].answerText").value("Stockholm"))
                .andExpect(jsonPath("$[1].answerText").value("Gothenburg"));

        verify(answerService).getAnswersByQuestionId(questionId);
    }

    @Test
    void createAnswerReturns201AndCreatedAnswer() throws Exception {
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        Answer savedAnswer = createAnswer(23L, "Stockholm", question);

        when(answerService.createAnswer(any(AnswerRequest.class), eq(questionId)))
                .thenReturn(savedAnswer);

        mockMvc.perform(post("/api/questions/{questionId}/answers", questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"Stockholm\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(23))
                .andExpect(jsonPath("$.answerText").value("Stockholm"))
                .andExpect(jsonPath("$.question.id").value(questionId));

        ArgumentCaptor<AnswerRequest> requestCaptor =
                ArgumentCaptor.forClass(AnswerRequest.class);

        verify(answerService).createAnswer(requestCaptor.capture(), eq(questionId));

        assertEquals("Stockholm", requestCaptor.getValue().getAnswerText());
    }

    @Test
    void createAnswerReturns400WhenAnswerTextIsBlank() throws Exception {
        Long questionId = 12L;

        mockMvc.perform(post("/api/questions/{questionId}/answers", questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"\"}"))
                .andExpect(status().isBadRequest());

        verify(answerService, never())
                .createAnswer(any(AnswerRequest.class), eq(questionId));
    }

    @Test
    void createAnswerReturns400WhenAnswerTextContainsOnlyWhitespace() throws Exception {
        Long questionId = 12L;

        mockMvc.perform(post("/api/questions/{questionId}/answers", questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verify(answerService, never())
                .createAnswer(any(AnswerRequest.class), eq(questionId));
    }

    @Test
    void submitAnswerReturns200AndCorrectResultWhenAnswerIsCorrect() throws Exception {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        AnswerResult result = new AnswerResult(
                true,
                "Stockholm",
                200,
                "Correct answer! You earned 200 points."
        );

        when(answerService.checkAnswer(
                any(AnswerRequest.class),
                eq(questionId),
                eq(gamePlayerId)
        )).thenReturn(result);

        mockMvc.perform(post(
                        "/api/game-players/{gamePlayerId}/questions/{questionId}/submit",
                        gamePlayerId,
                        questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"Stockholm\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctAnswer").value("Stockholm"))
                .andExpect(jsonPath("$.pointsAwarded").value(200))
                .andExpect(jsonPath("$.message")
                        .value("Correct answer! You earned 200 points."));

        ArgumentCaptor<AnswerRequest> requestCaptor =
                ArgumentCaptor.forClass(AnswerRequest.class);

        verify(answerService).checkAnswer(
                requestCaptor.capture(),
                eq(questionId),
                eq(gamePlayerId)
        );

        assertEquals("Stockholm", requestCaptor.getValue().getAnswerText());
    }

    @Test
    void submitAnswerReturns200AndIncorrectResultWhenAnswerIsWrong() throws Exception {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        AnswerResult result = new AnswerResult(
                false,
                null,
                0,
                "Answer not found. No points awarded."
        );

        when(answerService.checkAnswer(
                any(AnswerRequest.class),
                eq(questionId),
                eq(gamePlayerId)
        )).thenReturn(result);

        mockMvc.perform(post(
                        "/api/game-players/{gamePlayerId}/questions/{questionId}/submit",
                        gamePlayerId,
                        questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"Gothenburg\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.correctAnswer").doesNotExist())
                .andExpect(jsonPath("$.pointsAwarded").value(0))
                .andExpect(jsonPath("$.message")
                        .value("Answer not found. No points awarded."));

        verify(answerService).checkAnswer(
                any(AnswerRequest.class),
                eq(questionId),
                eq(gamePlayerId)
        );
    }

    @Test
    void submitAnswerReturns400WhenAnswerTextIsEmpty() throws Exception {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        mockMvc.perform(post(
                        "/api/game-players/{gamePlayerId}/questions/{questionId}/submit",
                        gamePlayerId,
                        questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"\"}"))
                .andExpect(status().isBadRequest());

        verify(answerService, never()).checkAnswer(
                any(AnswerRequest.class),
                eq(questionId),
                eq(gamePlayerId)
        );
    }

    @Test
    void submitAnswerReturns400WhenAnswerTextContainsOnlyWhitespace() throws Exception {
        Long questionId = 12L;
        Long gamePlayerId = 15L;

        mockMvc.perform(post(
                        "/api/game-players/{gamePlayerId}/questions/{questionId}/submit",
                        gamePlayerId,
                        questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verify(answerService, never()).checkAnswer(
                any(AnswerRequest.class),
                eq(questionId),
                eq(gamePlayerId)
        );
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

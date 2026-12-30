package com.brainfartiothesis.answer;

import com.brainfartiothesis.question.Question;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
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
        when(answerService.getAnswersByQuestionId(questionId)).thenReturn(List.of(firstAnswer, secondAnswer));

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
        when(answerService.createAnswer(any(AnswerRequest.class), eq(questionId))).thenReturn(savedAnswer);

        mockMvc.perform(post("/api/questions/{questionId}/answers", questionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"Stockholm\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(23))
                .andExpect(jsonPath("$.answerText").value("Stockholm"))
                .andExpect(jsonPath("$.question.id").value(questionId));

        ArgumentCaptor<AnswerRequest> requestCaptor = ArgumentCaptor.forClass(AnswerRequest.class);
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

        verify(answerService, never()).createAnswer(any(AnswerRequest.class), eq(questionId));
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

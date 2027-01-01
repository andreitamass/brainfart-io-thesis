package com.brainfartiothesis.question;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionController.class)
@ActiveProfiles("test")
class QuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionService questionService;

    @Test
    void getAllQuestionsReturns200AndQuestionList() throws Exception {
        Question firstQuestion = createQuestion(1L, "Name a fruit", "Food");
        Question secondQuestion = createQuestion(2L, "Name a country", "Geography");
        when(questionService.getAllQuestions()).thenReturn(List.of(firstQuestion, secondQuestion));

        mockMvc.perform(get("/api/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].questionText").value("Name a fruit"))
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[1].questionText").value("Name a country"))
                .andExpect(jsonPath("$[1].category").value("Geography"));

        verify(questionService).getAllQuestions();
    }

    @Test
    void getQuestionByIdReturnsQuestionAndPassesIdToService() throws Exception {
        Long questionId = 12L;
        Question question = createQuestion(questionId, "Name a capital city", "Geography");
        when(questionService.getQuestionById(questionId)).thenReturn(question);

        mockMvc.perform(get("/api/questions/{questionId}", questionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(questionId))
                .andExpect(jsonPath("$.questionText").value("Name a capital city"))
                .andExpect(jsonPath("$.category").value("Geography"))
                .andExpect(jsonPath("$.active").value(true));

        verify(questionService).getQuestionById(questionId);
    }

    @Test
    void createQuestionReturns201AndCreatedQuestion() throws Exception {
        Question savedQuestion = createQuestion(23L, "Name a river", "Geography");
        when(questionService.createQuestion(any(Question.class))).thenReturn(savedQuestion);

        mockMvc.perform(post("/api/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionText\":\"Name a river\",\"category\":\"Geography\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(23))
                .andExpect(jsonPath("$.questionText").value("Name a river"))
                .andExpect(jsonPath("$.category").value("Geography"))
                .andExpect(jsonPath("$.active").value(true));

        verify(questionService).createQuestion(any(Question.class));
    }

    @Test
    void createQuestionReturns400WhenQuestionTextIsBlank() throws Exception {
        mockMvc.perform(post("/api/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionText\":\"\",\"category\":\"Geography\"}"))
                .andExpect(status().isBadRequest());

        verify(questionService, never()).createQuestion(any(Question.class));
    }

    @Test
    void createQuestionReturns400WhenCategoryIsBlank() throws Exception {
        mockMvc.perform(post("/api/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionText\":\"Name a river\",\"category\":\"\"}"))
                .andExpect(status().isBadRequest());

        verify(questionService, never()).createQuestion(any(Question.class));
    }

    private Question createQuestion(Long id, String questionText, String category) {
        Question question = new Question();
        question.setId(id);
        question.setQuestionText(questionText);
        question.setCategory(category);
        return question;
    }
}

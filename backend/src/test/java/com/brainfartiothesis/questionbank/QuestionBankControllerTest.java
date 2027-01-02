package com.brainfartiothesis.questionbank;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionBankController.class)
class QuestionBankControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionBankService questionBankService;

    @Test
    void importEuropeanCountryQuestionCallsServiceAndReturnsImportSummary() throws Exception {
        when(questionBankService.importEuropeanCountryQuestion())
                .thenReturn(new QuestionBankImportResult(41L, "Nämn ett land i Europa.", 10, false));

        mockMvc.perform(post("/api/question-bank/european-country-question/import"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionId").value(41))
                .andExpect(jsonPath("$.questionText").value("Nämn ett land i Europa."))
                .andExpect(jsonPath("$.answerCount").value(10))
                .andExpect(jsonPath("$.alreadyExisted").value(false));

        verify(questionBankService).importEuropeanCountryQuestion();
    }
}

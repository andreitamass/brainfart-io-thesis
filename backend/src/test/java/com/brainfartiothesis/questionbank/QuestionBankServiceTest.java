package com.brainfartiothesis.questionbank;

import com.brainfartiothesis.answer.Answer;
import com.brainfartiothesis.answer.AnswerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.rarity.RarityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionBankServiceTest {

    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private WikidataService wikidataService;
    @Mock
    private WikimediaPageviewsService pageviewsService;
    @Mock
    private RarityService rarityService;
    @InjectMocks
    private QuestionBankService questionBankService;

    @Test
    void importEuropeanCountryQuestionSavesQuestionAndAnswersWithRelativeIndexes() {
        when(questionRepository.findByQuestionText("Nämn ett land i Europa.")).thenReturn(Optional.empty());
        when(wikidataService.getEuropeanCountries()).thenReturn(List.of("Italy", "France", "Norway"));
        when(pageviewsService.getTotalPageviews(any(), any(), any()))
                .thenReturn(OptionalLong.of(1_000), OptionalLong.of(500), OptionalLong.empty());
        when(questionRepository.save(any(Question.class))).thenAnswer(invocation -> {
            Question question = invocation.getArgument(0);
            question.setId(41L);
            return question;
        });
        when(rarityService.calculatePopularityIndexFromPageviews(1_000, 1_000)).thenReturn(100);
        when(rarityService.calculatePopularityIndexFromPageviews(500, 1_000)).thenReturn(50);

        QuestionBankImportResult result = questionBankService.importEuropeanCountryQuestion();

        assertEquals(41L, result.questionId());
        assertEquals("Nämn ett land i Europa.", result.questionText());
        assertEquals(2, result.answerCount());
        assertFalse(result.alreadyExisted());

        ArgumentCaptor<Answer> answerCaptor = ArgumentCaptor.forClass(Answer.class);
        verify(answerRepository, org.mockito.Mockito.times(2)).save(answerCaptor.capture());
        List<Answer> savedAnswers = answerCaptor.getAllValues();
        assertEquals(List.of("Italy", "France"), savedAnswers.stream().map(Answer::getAnswerText).toList());
        assertTrue(savedAnswers.stream().allMatch(answer -> answer.getQuestion().getId().equals(41L)));
        assertEquals(List.of(100, 50), savedAnswers.stream().map(Answer::getPopularityIndex).toList());
        verify(rarityService).calculatePopularityIndexFromPageviews(1_000, 1_000);
        verify(rarityService).calculatePopularityIndexFromPageviews(500, 1_000);
        verifySamePageviewPeriodForEveryCountry();
    }

    @Test
    void importEuropeanCountryQuestionReturnsExistingQuestionWithoutExternalCalls() {
        Question existing = new Question();
        existing.setId(9L);
        existing.setQuestionText("Nämn ett land i Europa.");
        when(questionRepository.findByQuestionText(existing.getQuestionText())).thenReturn(Optional.of(existing));
        when(answerRepository.findByQuestion_Id(9L)).thenReturn(List.of(new Answer(), new Answer()));

        QuestionBankImportResult result = questionBankService.importEuropeanCountryQuestion();

        assertEquals(9L, result.questionId());
        assertEquals(2, result.answerCount());
        assertTrue(result.alreadyExisted());
        verify(wikidataService, never()).getEuropeanCountries();
        verify(pageviewsService, never()).getTotalPageviews(any(), any(), any());
        verify(questionRepository, never()).save(any(Question.class));
        verify(answerRepository, never()).save(any(Answer.class));
    }

    @Test
    void importEuropeanCountryQuestionDoesNotSaveAnythingWhenNoPageviewDataExists() {
        when(questionRepository.findByQuestionText("Nämn ett land i Europa.")).thenReturn(Optional.empty());
        when(wikidataService.getEuropeanCountries()).thenReturn(List.of("Unknown country"));
        when(pageviewsService.getTotalPageviews(any(), any(), any())).thenReturn(OptionalLong.empty());

        assertThrows(IllegalStateException.class, questionBankService::importEuropeanCountryQuestion);

        verify(questionRepository, never()).save(any(Question.class));
        verify(answerRepository, never()).save(any(Answer.class));
    }

    private void verifySamePageviewPeriodForEveryCountry() {
        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(pageviewsService, org.mockito.Mockito.times(3))
                .getTotalPageviews(any(), startCaptor.capture(), endCaptor.capture());
        assertEquals(startCaptor.getAllValues().get(0), startCaptor.getAllValues().get(1));
        assertEquals(startCaptor.getAllValues().get(1), startCaptor.getAllValues().get(2));
        assertEquals(endCaptor.getAllValues().get(0), endCaptor.getAllValues().get(1));
        assertEquals(endCaptor.getAllValues().get(1), endCaptor.getAllValues().get(2));
        assertEquals(29, startCaptor.getValue().until(endCaptor.getValue()).getDays());
    }
}

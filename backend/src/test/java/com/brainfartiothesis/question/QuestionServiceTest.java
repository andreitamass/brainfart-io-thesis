package com.brainfartiothesis.question;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QuestionService questionService;

    @Test
    void getAllQuestionsReturnsAllQuestionsFromRepository() { //tests that all questions returns
        Question firstQuestion = createQuestion(1L, "Name a fruit", "Food");
        Question secondQuestion = createQuestion(2L, "Name a country", "Geography");
        List<Question> questions = List.of(firstQuestion, secondQuestion);
        when(questionRepository.findAll()).thenReturn(questions);

        List<Question> result = questionService.getAllQuestions();

        assertEquals(questions, result);
        verify(questionRepository).findAll();
    }

    @Test
    void getQuestionByIdReturnsQuestionWhenItExists() { //tests that correct question returns
        Long questionId = 1L;
        Question question = createQuestion(questionId, "Name a fruit", "Food");
        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));

        Question result = questionService.getQuestionById(questionId);

        assertSame(question, result);
        verify(questionRepository).findById(questionId);
    }

    @Test
    void getQuestionByIdThrowsWhenQuestionDoesNotExist() { //tests that exception is thrown when question is missing
        Long questionId = 99L;
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> questionService.getQuestionById(questionId)
        );

        assertEquals("Question not found", exception.getMessage());
        verify(questionRepository).findById(questionId);
    }

    @Test
    void createQuestionSavesAndReturnsQuestion() { //tests that questions is sent to repository and saved
        Question questionToSave = createQuestion(null, "Name a fruit", "Food");
        Question savedQuestion = createQuestion(1L, "Name a fruit", "Food");
        when(questionRepository.save(questionToSave)).thenReturn(savedQuestion);

        Question result = questionService.createQuestion(questionToSave);

        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(questionRepository).save(questionCaptor.capture());
        Question savedArgument = questionCaptor.getValue();
        assertEquals("Name a fruit", savedArgument.getQuestionText());
        assertEquals("Food", savedArgument.getCategory());
        assertSame(savedQuestion, result);
        assertEquals(1L, result.getId());
    }

    private Question createQuestion(Long id, String questionText, String category) { //Help method
        Question question = new Question();
        question.setId(id);
        question.setQuestionText(questionText);
        question.setCategory(category);
        return question;
    }
}

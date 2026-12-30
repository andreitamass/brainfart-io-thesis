package com.brainfartiothesis.answer;

import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnswerServiceTest {

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private AnswerService answerService;

    @Test
    void getAnswersByQuestionIdReturnsAnswersForQuestion() { //test that correct answer is returned for specific questionId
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
    void createAnswerSavesAnswerWithTextAndQuestionWhenQuestionExists() { //tests that question is found, answer is set to Stockholm, answer is connected to correct question, answer is saved and returned
        Long questionId = 12L;
        Question question = createQuestion(questionId);
        AnswerRequest request = new AnswerRequest();
        request.setAnswerText("Stockholm");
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
    void createAnswerThrowsAndDoesNotSaveWhenQuestionDoesNotExist() { //test that exception is thrown if no answer is saved and question is missing
        Long questionId = 99L;
        AnswerRequest request = new AnswerRequest();
        request.setAnswerText("Stockholm");
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> answerService.createAnswer(request, questionId)
        );

        assertEquals("Question not found", exception.getMessage());
        verify(questionRepository).findById(questionId);
        verify(answerRepository, never()).save(any(Answer.class));
    }

    private Question createQuestion(Long id) { //help method
        Question question = new Question();
        question.setId(id);
        question.setQuestionText("Name a capital city");
        question.setCategory("Geography");
        return question;
    }

    private Answer createAnswer(Long id, String answerText, Question question) { //help method
        Answer answer = new Answer();
        answer.setId(id);
        answer.setAnswerText(answerText);
        answer.setQuestion(question);
        return answer;
    }
}

package com.brainfartiothesis.question;

import com.brainfartiothesis.answer.Answer;
import com.brainfartiothesis.answer.AnswerRequest;
import com.brainfartiothesis.answer.AnswerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QuestionAnswerIntegrationTest {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private AnswerService answerService;

    @Test
    void createQuestionAndRetrieveIt() {
        Question question = createQuestion("Name a capital city", "Geography");

        Question savedQuestion = questionService.createQuestion(question);

        assertNotNull(savedQuestion.getId());

        Question retrievedQuestion = questionService.getQuestionById(savedQuestion.getId());

        assertEquals("Name a capital city", retrievedQuestion.getQuestionText());
        assertEquals("Geography", retrievedQuestion.getCategory());
    }

    @Test
    void createAnswerAndRetrieveIt() {
        Question savedQuestion = questionService.createQuestion(
                createQuestion("Name a capital city", "Geography")
        );
        AnswerRequest request = new AnswerRequest("Stockholm");

        Answer savedAnswer = answerService.createAnswer(request, savedQuestion.getId());

        assertNotNull(savedAnswer.getId());

        List<Answer> answers = answerService.getAnswersByQuestionId(savedQuestion.getId());

        assertEquals(1, answers.size());
        assertEquals("Stockholm", answers.get(0).getAnswerText());
        assertEquals(savedQuestion.getId(), answers.get(0).getQuestion().getId());
    }

    @Test
    void createMultipleAnswersForOneQuestion() {
        Question savedQuestion = questionService.createQuestion(
                createQuestion("Name a capital city", "Geography")
        );
        answerService.createAnswer(new AnswerRequest("Stockholm"), savedQuestion.getId());
        answerService.createAnswer(new AnswerRequest("Oslo"), savedQuestion.getId());

        List<Answer> answers = answerService.getAnswersByQuestionId(savedQuestion.getId());

        assertEquals(2, answers.size());
        assertTrue(answers.stream().anyMatch(answer -> answer.getAnswerText().equals("Stockholm")));
        assertTrue(answers.stream().anyMatch(answer -> answer.getAnswerText().equals("Oslo")));
        assertTrue(answers.stream().allMatch(
                answer -> answer.getQuestion().getId().equals(savedQuestion.getId())
        ));
    }

    private Question createQuestion(String questionText, String category) {
        Question question = new Question();
        question.setQuestionText(questionText);
        question.setCategory(category);
        return question;
    }
}

package com.brainfartiothesis.game;

import com.brainfartiothesis.question.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    @Test
    void getCurrentQuestionReturnsQuestionAtCurrentQuestionNumber() {
        Question firstQuestion = createQuestion("First question");
        Question secondQuestion = createQuestion("Second question");
        Question thirdQuestion = createQuestion("Third question");
        Game game = new Game();
        game.setQuestions(List.of(firstQuestion, secondQuestion, thirdQuestion));
        game.setCurrentQuestionNumber(2);

        Question result = game.getCurrentQuestion();

        assertSame(secondQuestion, result);
    }

    @Test
    void getCurrentQuestionThrowsWhenQuestionsAreNull() {
        Game game = new Game();
        game.setQuestions(null);
        game.setCurrentQuestionNumber(1);

        assertThrows(IllegalStateException.class, game::getCurrentQuestion);
    }

    @Test
    void getCurrentQuestionThrowsWhenCurrentQuestionNumberIsLessThanOne() {
        Game game = new Game();
        game.setQuestions(List.of(createQuestion("First question")));
        game.setCurrentQuestionNumber(0);

        assertThrows(IllegalStateException.class, game::getCurrentQuestion);
    }

    @Test
    void getCurrentQuestionThrowsWhenCurrentQuestionNumberExceedsQuestionCount() {
        Game game = new Game();
        game.setQuestions(List.of(createQuestion("First question")));
        game.setCurrentQuestionNumber(2);

        assertThrows(IllegalStateException.class, game::getCurrentQuestion);
    }

    private Question createQuestion(String questionText) {
        Question question = new Question();
        question.setQuestionText(questionText);
        question.setCategory("Test category");
        return question;
    }
}

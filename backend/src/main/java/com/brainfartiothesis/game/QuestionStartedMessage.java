package com.brainfartiothesis.game;

public class QuestionStartedMessage { //DTO

    private final Long questionId;
    private final String questionText;
    private final int questionNumber;
    private final int timeLimit;

    public QuestionStartedMessage(Long questionId, String questionText, int questionNumber, int timeLimit) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.questionNumber = questionNumber;
        this.timeLimit = timeLimit;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public int getTimeLimit() {
        return timeLimit;
    }
}

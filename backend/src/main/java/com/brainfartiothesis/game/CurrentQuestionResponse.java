package com.brainfartiothesis.game;

public class CurrentQuestionResponse { //DTO

    private final String questionText;
    private final String category;
    private final int currentQuestionNumber;
    private final String status;

    public CurrentQuestionResponse(String questionText, String category, int currentQuestionNumber, String status) {
        this.questionText = questionText;
        this.category = category;
        this.currentQuestionNumber = currentQuestionNumber;
        this.status = status;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getCategory() {
        return category;
    }

    public int getCurrentQuestionNumber() {
        return currentQuestionNumber;
    }

    public String getStatus() {
        return status;
    }
}

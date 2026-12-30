package com.brainfartiothesis.answer;

import jakarta.validation.constraints.NotBlank;

public class AnswerRequest {

    @NotBlank
    private String answerText;

    public AnswerRequest() {
    }

    public AnswerRequest(String answerText) {
        this.answerText = answerText;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}

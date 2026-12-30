package com.brainfartiothesis.answer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AnswerRequest {

    @NotBlank
    private String answerText;
    @NotNull
    private Long questionId;

    public AnswerRequest() {
    }

    public AnswerRequest(String answerText, Long questionId) {
        this.answerText = answerText;
        this.questionId = questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
}

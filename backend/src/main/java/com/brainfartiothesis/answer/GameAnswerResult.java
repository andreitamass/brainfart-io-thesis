package com.brainfartiothesis.answer;

public class GameAnswerResult {

    private final boolean correct;
    private final String message;

    public GameAnswerResult(boolean correct, String message) {
        this.correct = correct;
        this.message = message;
    }

    public boolean isCorrect() {
        return correct;
    }

    public String getMessage() {
        return message;
    }
}

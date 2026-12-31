package com.brainfartiothesis.answer;

public class AnswerResult { //DTO

    private final boolean correct;
    private final String correctAnswer;
    private final int pointsAwarded;
    private final String message;

    public AnswerResult(boolean correct, String correctAnswer, int pointsAwarded, String message) { //Constructor
        this.correct = correct;
        this.correctAnswer = correctAnswer;
        this.pointsAwarded = pointsAwarded;
        this.message = message;
    }

    public boolean isCorrect() {
        return correct;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public int getPointsAwarded() {
        return pointsAwarded;
    }

    public String getMessage() {
        return message;
    }
}

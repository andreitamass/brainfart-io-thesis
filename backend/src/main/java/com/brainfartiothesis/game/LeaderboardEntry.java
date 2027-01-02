package com.brainfartiothesis.game;

public class LeaderboardEntry { //DTO

    private final String nickname;
    private final int score;

    public LeaderboardEntry(String nickname, int score) {
        this.nickname = nickname;
        this.score = score;
    }

    public String getNickname() {
        return nickname;
    }

    public int getScore() {
        return score;
    }
}

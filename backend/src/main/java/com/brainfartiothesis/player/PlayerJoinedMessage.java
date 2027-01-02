package com.brainfartiothesis.player;

public class PlayerJoinedMessage { //DTO

    private final Long playerId;
    private final String nickname;

    public PlayerJoinedMessage(Long playerId, String nickname) {
        this.playerId = playerId;
        this.nickname = nickname;
    }

    public Long getPlayerId() {
        return playerId;
    }

    public String getNickname() {
        return nickname;
    }
}
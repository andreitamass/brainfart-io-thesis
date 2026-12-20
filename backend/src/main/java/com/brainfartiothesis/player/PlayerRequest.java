package com.brainfartiothesis.player;

import jakarta.validation.constraints.NotBlank;

public class PlayerRequest {

    @NotBlank(message = "You must insert a nickname") //Nickname cannot be empty
    private String nickname;

    @NotBlank(message = "You must insert a room code")
    private String roomCode;

    public String getNickname() { //Gets player nickname
        return nickname;
    }

    public void setNickname(String nickname) { //Sets player nickname
        this.nickname = nickname;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }
}

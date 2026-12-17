package com.brainfartiothesis.room;

import jakarta.validation.constraints.NotBlank;

//DTO, gets information from frontend

public class RoomRequest { //Data Transfer Object (DTO), User in client can choose name, max players, status and room code is decided by backend

    @NotBlank(message = "Room name must not be empty") //NotBlank does not allow empty text
    private String roomName; //Room name

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

}

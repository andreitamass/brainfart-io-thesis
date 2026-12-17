package com.brainfartiothesis.room;

import jakarta.persistence.*;

//Model for game room

@Entity //Class is a entity to be saved in database
@Table(name = "rooms") //Table to be named rooms
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //ID for room in database

    @Column(nullable = false)
    private String roomName; //Name of the room

    @Column(nullable = false, unique = true, length = 6)
    private String roomCode; //Code that users will use to join rooms

    @Column(nullable = false)
    private String status; //Status of room, WAITING, PLAYING or FINISHED

    @Column(nullable = false)
    private int maxPlayers; //Max capacity of room

    public Room() { //Constructor
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
}

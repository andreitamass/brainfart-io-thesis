package com.brainfartiothesis.room;

import jakarta.persistence.*;

@Entity //Class to be saved in database
@Table(name = "rooms") //Table to be named rooms
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //ID for room in database

    private String roomName; //Name of the room
    private String roomCode; //Code that users will use to join rooms
    private String status; //Status of room, WAITING, PLAYING or FINISHED
    private int maxPlayers; //Max capacity of room



}

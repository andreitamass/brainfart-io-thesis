package com.brainfartiothesis.player;


import com.brainfartiothesis.room.Room;
import jakarta.persistence.*;

//Model for player

@Entity
@Table(name = "players") //Table players
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) //Nickname cannot be empty in column
    private String nickname;

    @ManyToOne //Room can have many players
    @JoinColumn(name = "room_id", nullable = false) //Specifies foreign key column
    private Room room;

    public Player() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
}

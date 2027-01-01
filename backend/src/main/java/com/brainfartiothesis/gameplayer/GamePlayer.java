package com.brainfartiothesis.gameplayer;

import com.brainfartiothesis.game.Game;
import com.brainfartiothesis.player.Player;
import jakarta.persistence.*;

//Model for GamePlayer
//Represents a players participation in a specific match.
//Re-uses Player objects to make new GamePlayer objects for new matches

@Entity
@Table(name = "gameplayers")
public class GamePlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int score = 0; //Represents a specific players score in variable score, to always start on 0 on every new match

    @Column(nullable = false)
    private boolean answeredCorrectly = false; //Checks if user has answered

    @Column
    private String submittedAnswer;

    @Column(nullable = false)
    private String status = "ACTIVE"; //Status for match, to always start as ACTIVE when match/new match starts


    @ManyToOne //Many "GamePlayers" can be related to one Player because player can participate in multiple matches
    @JoinColumn(name = "game_id", nullable = false) //Specifies foreign key column, game_id has id for match
    private Game game; //Every GamePlayer is connected to a Game object

    @ManyToOne //Many Players can be related to many GamePlayers, due to players being able to play many matches
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    public GamePlayer() { //Constructor for JPA to make objects of class
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getScore() {
        return score;
    }

    public boolean isAnsweredCorrectly() {
        return answeredCorrectly;
    }

    public void setAnsweredCorrectly(boolean answeredCorrectly) {
        this.answeredCorrectly = answeredCorrectly;
    }

    public String getSubmittedAnswer() {
        return submittedAnswer;
    }

    public void setSubmittedAnswer(String submittedAnswer) {
        this.submittedAnswer = submittedAnswer;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}

package com.brainfartiothesis.game;

import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.room.Room;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

//Model for game
//Represents a specific match

@Entity //Class is a entity to be saved in database
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private int currentQuestionNumber;

    @Column(nullable = false)
    private int totalQuestions;

    @Column(nullable = false)
    private LocalDateTime questionStartedAt;

    @Column(nullable = false)
    private String status;

    @ManyToMany //Checks what question belongs to what match
    @JoinTable(name = "game_questions", joinColumns = @JoinColumn(name = "game_id"), inverseJoinColumns = @JoinColumn(name = "question_id")
    )
    private List<Question> questions;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    public Question getCurrentQuestion() {
        if (questions == null || currentQuestionNumber < 1 || //Checks that list exists
                currentQuestionNumber > questions.size()) { //Stops questions which are either 0 or 11
            throw new IllegalStateException("No current question available");
        }

        return questions.get(currentQuestionNumber - 1);
    }

    public void nextQuestion() { //Method for next question
        if (currentQuestionNumber >= totalQuestions) { //If wwe are not on last question
            status = "FINISHED";
        } else {
            currentQuestionNumber++; //add new question
        }
    }

    public boolean isQuestionTimeUp() { //Timer

        Duration duration = Duration.between(questionStartedAt, LocalDateTime.now());
        return duration.getSeconds() >= 20;
    }

    public Game() { //Constructor
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getCurrentQuestionNumber() {
        return currentQuestionNumber;
    }

    public void setCurrentQuestionNumber(int currentQuestionNumber) {
        this.currentQuestionNumber = currentQuestionNumber;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public void setQuestionStartedAt(LocalDateTime questionStartedAt) {
        this.questionStartedAt = questionStartedAt;
    }
}

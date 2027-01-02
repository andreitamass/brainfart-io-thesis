package com.brainfartiothesis.game;

import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.player.Player;
import com.brainfartiothesis.player.PlayerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import com.brainfartiothesis.room.RoomWebSocketService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service //Service
public class GameService {

    private final GameRepository gameRepository; //Handles match
    private final RoomRepository roomRepository; //Finds room
    private final GamePlayerRepository gamePlayerRepository; //Handles players in specific match
    private final PlayerRepository playerRepository; //Handles players
    private final QuestionRepository questionRepository;
    private final RoomWebSocketService roomWebSocketService;

    //Constructor injection
    public GameService(GameRepository gameRepository, RoomRepository roomRepository, GamePlayerRepository gamePlayerRepository,  PlayerRepository playerRepository,  QuestionRepository questionRepository,  RoomWebSocketService roomWebSocketService) {
        this.gameRepository = gameRepository;
        this.roomRepository = roomRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.playerRepository = playerRepository;
        this.questionRepository = questionRepository;
        this.roomWebSocketService = roomWebSocketService;
    }

    public void startGame(String roomCode) { //Method for starting game

        Room room = roomRepository.findByRoomCode(roomCode) //Gets room from roomCode
                .orElseThrow(() -> new RuntimeException("Room not found"));

        List<Question> questions = questionRepository.findRandomQuestions(); //Gets 10 random questions

        if (questions.size() < 10) { //Checks if there is 10 questions
            throw new RuntimeException("Not enough active questions available");
        }

        Game game = new  Game(); //Creates match object

        game.setQuestions(questions); //Sets questions to match

        game.setRoom(room); //Connects match to room we got above

        game.setCurrentQuestionNumber(1); //set current question to 1 at start of game
        game.setTotalQuestions(10); //sets total of 10 questions in one game
        game.setStatus("ACTIVE"); //sets status of game to Active
        game.setQuestionStartedAt(LocalDateTime.now());

        gameRepository.save(game); //Saves match in database

        Question currentQuestion = game.getCurrentQuestion();

        //Saves game before gamePlayer because gamePlayer needs match ID which is saved in database

        List<Player> players = playerRepository.findByRoom(room); //Gets all players that are linked to specific room

        for  (Player player : players) { //Loops thru player class, for each player in "player" and "players" which is list of all players

            GamePlayer gamePlayer = new GamePlayer(); //creates new gamePlayer object for each player

            gamePlayer.setGame(game); //Connects participation to new game
            gamePlayer.setPlayer(player); //Connects participation to current player in loop

            gamePlayerRepository.save(gamePlayer); //saves every gamePlayer in database

        }

        QuestionStartedMessage message = new QuestionStartedMessage( //Creates message
                currentQuestion.getId(),
                currentQuestion.getQuestionText(),
                game.getCurrentQuestionNumber(),
                20
        );

        roomWebSocketService.sendQuestionStarted(game.getId(), message); //Sends question to all players

    }

    public Game getGame(Long gameId) { //Method gets match-id and returns game object

        Game game =  gameRepository.findById(gameId) //Searches for game in database
                .orElseThrow(() -> new RuntimeException("Game not found")); //if game is not found, throw exception

        return game; //Return match to method

    }

    public List<LeaderboardEntry> getGameScore (Long gameId) { //Gets match id, and then score for that match

        List<GamePlayer> gamePlayers = gamePlayerRepository.findByGame_Id(gameId);//gets all gameplayer posters for respective match
        gamePlayers.sort(Comparator.comparingInt(GamePlayer::getScore).reversed());
        List<LeaderboardEntry> leaderboard = new ArrayList<>(); //adds object to leaderboard

        for (GamePlayer gamePlayer : gamePlayers) { //Going through all GamePlayers
            LeaderboardEntry entry = new LeaderboardEntry(
                    gamePlayer.getPlayer().getNickname(), //Gets players score and nickname
                    gamePlayer.getScore()
            );

            leaderboard.add(entry); //Adds it leaderboard
        }

        return leaderboard; //returns result
    }

    public CurrentQuestionResponse getCurrentQuestion(Long gameId) {
        Game game = gameRepository.findById(gameId) //Finds the game by sending gameId to repository
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));

        try {
            Question question = game.getCurrentQuestion(); //Using method in Question class
            return new CurrentQuestionResponse(
                    question.getQuestionText(), //Gets question text
                    question.getCategory(), //Gets category
                    game.getCurrentQuestionNumber(), //Gets question number
                    game.getStatus() //Gets match status, then sends this to DTO
            );
        } catch (IllegalStateException exception) { //Error handler
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Current question not found", exception);
        }
    }

    @Transactional //Grouping multiple database operations into a single unit
    public Game nextQuestion(Long gameId) { //Goes to next question in match

        Game game = gameRepository.findById(gameId) //Gets match from database
                .orElseThrow(() -> new RuntimeException("Game not found"));

        game.nextQuestion(); //Calls method from Game which goes to next question

        if (game.getStatus().equals("ACTIVE")) { //Checks if match is still active

            game.setQuestionStartedAt(LocalDateTime.now());

            List<GamePlayer> gamePlayers = gamePlayerRepository.findByGame_Id(gameId); //Gets all players from match

            for (GamePlayer gamePlayer : gamePlayers) {
                gamePlayer.setAnsweredCorrectly(false); //Loops through all GamePlayer objects in list, puts their boolean value as false
                gamePlayer.setSubmittedAnswer(null);
            }

            gamePlayerRepository.saveAll(gamePlayers); //Saves the player changes

            Question currentQuestion = game.getCurrentQuestion(); //Gets new question

            QuestionStartedMessage message = new QuestionStartedMessage( //Creates message
                    currentQuestion.getId(),
                    currentQuestion.getQuestionText(),
                    game.getCurrentQuestionNumber(),
                    20
            );

            roomWebSocketService.sendQuestionStarted(gameId, message); //Sends message to players in room

        }

        return gameRepository.save(game); //Saves match
    }

}

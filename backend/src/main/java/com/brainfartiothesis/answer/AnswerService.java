package com.brainfartiothesis.answer;

import com.brainfartiothesis.game.Game;
import com.brainfartiothesis.game.GameRepository;
import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository; //Gets accepted answers from database
    private final QuestionRepository questionRepository; //Checks that question exists
    private final AnswerValidationService answerValidationService; //Normalize answers
    private final GamePlayerRepository gamePlayerRepository;
    private final GameRepository gameRepository;

    public AnswerService(AnswerRepository answerRepository, QuestionRepository questionRepository, AnswerValidationService answerValidationService, GamePlayerRepository gamePlayerRepository, GameRepository gameRepository) {
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.answerValidationService = answerValidationService;
        this.gamePlayerRepository = gamePlayerRepository;
        this.gameRepository = gameRepository;
    }

    public List<Answer> getAnswersByQuestionId(Long questionId) { //Method to get answer for specific question
        return answerRepository.findByQuestion_Id(questionId); //calls repository method and searches for all answers for id question
    }

    public Answer createAnswer(AnswerRequest answerRequest, Long questionId) {//method gets to variables, the one that contains the answer, and the one which tells us what questions it is
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found")); //Gets questions

        Answer answer = new Answer(); //Creates an empty answer object

        answer.setQuestion(question); //connects answer to right question
        answer.setAnswerText(answerRequest.getAnswerText()); //sets answer text

        return answerRepository.save(answer); //saves it in database

    }

    @Transactional
    public GameAnswerResult submitAnswer(AnswerRequest answerRequest, Long gameId, Long playerId) { //Gets, users answer, which user and which match
        Game game = gameRepository.findById(gameId) //Gets match object from database
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));

        if (!"ACTIVE".equals(game.getStatus())) { //Checks if match is active
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Game is not active");
        }

        if (game.isQuestionTimeUp()) { //Checks timer
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Question time has expired");
        }

        GamePlayer gamePlayer = gamePlayerRepository.findByGame_IdAndPlayer_Id(gameId, playerId) //Check GP repository for right participater
                .orElseThrow(() -> new ResponseStatusException( //We check GamePlayer because its there score and answers are saved
                        HttpStatus.NOT_FOUND,
                        "Player does not belong to this game"
                ));

        if (gamePlayer.isAnsweredCorrectly() || gamePlayer.getSubmittedAnswer() != null) { //Checks if user has answered
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Player has already answered this question");
        }

        Question currentQuestion; //Checks if there is any questions by method in Game
        try {
            currentQuestion = game.getCurrentQuestion();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Game has no current question", exception);
        }

        String submittedAnswer = answerRequest.getAnswerText().trim(); //Removes spaces
        String normalizedPlayerAnswer = answerValidationService.normalizeAnswer(submittedAnswer); //Normalizes text
        List<Answer> acceptedAnswers = answerRepository.findByQuestion_Id(currentQuestion.getId()); //Gets all accepted answers for that question

        boolean correct = !normalizedPlayerAnswer.isEmpty() && acceptedAnswers.stream()//Checks if answer is correct
                .map(Answer::getAnswerText) //Gets answer from answer object
                .map(answerValidationService::normalizeAnswer) //Normalizes every accept answer
                .anyMatch(normalizedPlayerAnswer::equals); //Checks if there is a right answer as the user has answered

        gamePlayer.setSubmittedAnswer(submittedAnswer); //What user answered
        gamePlayer.setAnsweredCorrectly(correct); //If answer is correct
        gamePlayerRepository.save(gamePlayer); //Saves changes in database

        if (correct) {
            return new GameAnswerResult(true, "Correct answer.");
        }
        return new GameAnswerResult(false, "Answer not found.");
    }


}

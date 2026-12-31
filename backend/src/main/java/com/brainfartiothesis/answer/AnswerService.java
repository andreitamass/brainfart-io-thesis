package com.brainfartiothesis.answer;

import com.brainfartiothesis.gameplayer.GamePlayer;
import com.brainfartiothesis.gameplayer.GamePlayerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.rarity.RarityService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository; //Gets accepted answers from database
    private final QuestionRepository questionRepository; //Checks that question exists
    private final AnswerValidationService answerValidationService; //Normalize answers
    private final RarityService rarityService; //Counts score
    private final GamePlayerRepository gamePlayerRepository;

    public AnswerService(AnswerRepository answerRepository,
                         QuestionRepository questionRepository,
                         AnswerValidationService answerValidationService,
                         RarityService rarityService, GamePlayerRepository gamePlayerRepository) {
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.answerValidationService = answerValidationService;
        this.rarityService = rarityService;
        this.gamePlayerRepository = gamePlayerRepository;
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

    public AnswerResult checkAnswer(AnswerRequest answerRequest, Long questionId, Long gamePlayerId) { //Gets users answer and the question to it
        questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found")); //Checks if questions exists

        GamePlayer gamePlayer = gamePlayerRepository.findById(gamePlayerId) //Searches after player game post in database
                .orElseThrow(() -> new RuntimeException("GamePlayer not found"));

        boolean questionBelongsToGame = gamePlayer.getGame() //Gets match which player is participating in
                .getQuestions() //Gets the matchs 10 chosen questions
                .stream()
                .anyMatch(question -> question.getId().equals(questionId)); //Goes thru questions and searches for a questions where questionsId matches

        if (!questionBelongsToGame) { //If questions is not found
            throw new RuntimeException("Question does not belong to this game");
        }

        //IF to make user not able to get more points of the same answer
        if (gamePlayer.isAnsweredCorrectly()) { //Gets player boolean value, if its true then the following runs
            return new AnswerResult( //Method closes so user cannot get more points for same answer
                    false,
                    null,
                    0,
                    "You have already answered this question."
            );
        }

        String normalizedPlayerAnswer = answerValidationService.normalizeAnswer(answerRequest.getAnswerText()); //Normalize texts
        List<Answer> acceptedAnswers = answerRepository.findByQuestion_Id(questionId); //Gets all accepted answers to question

        if (!normalizedPlayerAnswer.isEmpty()) { //Checks so normalize answer is not empty
            for (Answer acceptedAnswer : acceptedAnswers) { //Loops thru accepted answers
                String normalizedAcceptedAnswer = answerValidationService.normalizeAnswer(acceptedAnswer.getAnswerText()); //Normalize the accepted answer

                if (!normalizedAcceptedAnswer.isEmpty() //Compares if both normalize answers are accepted
                        && normalizedAcceptedAnswer.equals(normalizedPlayerAnswer)) {

                    int pointsAwarded = rarityService.calculateScore(acceptedAnswer.getPopularityIndex()); //Gets popularity index from database, sends it to rarity service which calculates points
                    gamePlayer.setScore(gamePlayer.getScore() + pointsAwarded); //Gets player current points and add the new points
                    gamePlayer.setAnsweredCorrectly(true); //Answer correct is true
                    gamePlayerRepository.save(gamePlayer); //saves changes in database
                    String message = "Correct answer! You earned " + pointsAwarded + " points.";

                    return new AnswerResult(true, acceptedAnswer.getAnswerText(), pointsAwarded, message); //Creates result
                }
            }
        }

        return new AnswerResult(false, null, 0, "Answer not found. No points awarded."); //If no match is found
    }


}

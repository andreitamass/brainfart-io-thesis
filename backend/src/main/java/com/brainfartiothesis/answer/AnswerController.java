package com.brainfartiothesis.answer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/answers/question/{questionId}") //GET endpoint
    public ResponseEntity<List<Answer>> getAnswerByQuestionId(@PathVariable Long questionId) { //{questionsId} gets value and puts it with PathVariable in questionId
        return ResponseEntity.ok(answerService.getAnswersByQuestionId(questionId)); //answerService gets answer for respective question
    }

    @PostMapping("/questions/{questionId}/answers") //Post endpoint, to add a answer to a specific question
    public ResponseEntity<Answer> createAnswer(@Valid @RequestBody AnswerRequest answerRequest, @PathVariable Long questionId) { //Converts JSON to AnswerRequest object, valid validates
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(answerService.createAnswer(answerRequest, questionId)); //Sends answer to service, which calls repository and saves it in database
    }

    @PostMapping("/game-players/{gamePlayerId}/questions/{questionId}/submit")
    public ResponseEntity<AnswerResult> checkAnswer(@Valid @RequestBody AnswerRequest answerRequest, @PathVariable Long gamePlayerId, @PathVariable Long questionId) {
        return ResponseEntity.ok(answerService.checkAnswer(answerRequest, questionId, gamePlayerId)); //sends information to service
    }


}

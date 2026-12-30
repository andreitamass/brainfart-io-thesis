package com.brainfartiothesis.answer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/question/{questionId}") //GET endpoint
    public ResponseEntity<List<Answer>> getAnswerByQuestionId(@PathVariable Long questionId) { //{questionsId} gets value and puts it with PathVariable in questionId
        return ResponseEntity.ok(answerService.getAnswersByQuestionId(questionId)); //answerService gets answer for respective question
    }

    @PostMapping //Post endpoint
    public ResponseEntity<Answer> createAnswer(@Valid @RequestBody AnswerRequest answerRequest) { //Converts JSON to Answer object, valid validates
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(answerService.createAnswer(answerRequest)); //Sends answer to service, which calls repository and saves it in database
    }


}

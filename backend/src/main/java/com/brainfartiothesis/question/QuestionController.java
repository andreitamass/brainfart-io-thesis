package com.brainfartiothesis.question;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() { //returns a HTTP call with list with question objects
        return ResponseEntity.ok(questionService.getAllQuestions()); //calls service, which calls repository to get questions from database
    }

    @GetMapping("/{questionId}") //END-point for questionId
    public ResponseEntity<Question> getQuestionById(@PathVariable Long questionId) { //Inserts value in questionId variable
        return ResponseEntity.ok(questionService.getQuestionById(questionId)); //service calls repository to find question in database
    }

    @PostMapping //POST END-point
    public ResponseEntity<Question> createQuestion(@Valid @RequestBody Question question) { //Req converts JSON to Question-object
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.createQuestion(question)); //object is sent to service, service calls repository which saves question in database
    }



}

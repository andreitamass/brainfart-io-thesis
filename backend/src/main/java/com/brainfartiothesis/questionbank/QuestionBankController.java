package com.brainfartiothesis.questionbank;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/question-bank")
public class QuestionBankController {

    private final QuestionBankService questionBankService;

    public QuestionBankController(QuestionBankService questionBankService) {
        this.questionBankService = questionBankService;
    }

    @PostMapping("/european-country-question/import") //Post endpoint, make operation to make and save information in database
    public ResponseEntity<QuestionBankImportResult> importEuropeanCountryQuestion() { //Returns a HTTP-request which contains QuestionBankImportResult
        return ResponseEntity.ok(questionBankService.importEuropeanCountryQuestion()); //Call questionBankService and return result with 200 OK
    }
}

package com.brainfartiothesis.question;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> getAllQuestions() { //returns list with questions-objects
        return questionRepository.findAll(); //finds all questions in database and returns them
    }

    public Question getQuestionById(Long id) { //Get specific questions by ID
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    public Question createQuestion(Question question) { //Creates question
        return questionRepository.save(question);
    }



}

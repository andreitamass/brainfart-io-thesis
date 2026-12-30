package com.brainfartiothesis.answer;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;

    public AnswerService(AnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    public List<Answer> getAnswersByQuestionId(Long questionId) { //Method to get answer for specific question
        return answerRepository.findByQuestion_Id(questionId); //calls repository method and searches for all answers for id question
    }

    public Answer createAnswer(Answer answer) { //creates a answer
        return answerRepository.save(answer); //saves it in database
    }


}

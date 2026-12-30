package com.brainfartiothesis.answer;

import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;

    public AnswerService(AnswerRepository answerRepository,  QuestionRepository questionRepository) {
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
    }

    public List<Answer> getAnswersByQuestionId(Long questionId) { //Method to get answer for specific question
        return answerRepository.findByQuestion_Id(questionId); //calls repository method and searches for all answers for id question
    }

    public Answer createAnswer(AnswerRequest answerRequest) {//creates a answer
        Question question = questionRepository.findById(answerRequest.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Answer answer = new Answer();

        answer.setQuestion(question);
        answer.setAnswerText(answerRequest.getAnswerText());

        return answerRepository.save(answer); //saves it in database

    }


}

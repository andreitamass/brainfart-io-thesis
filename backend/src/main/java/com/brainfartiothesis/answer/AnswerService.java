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

    public Answer createAnswer(AnswerRequest answerRequest, Long questionId) {//method gets to variables, the one that contains the answer, and the one which tells us what questions it is
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found")); //Gets questions

        Answer answer = new Answer(); //Creates an empty answer object

        answer.setQuestion(question); //connects answer to right question
        answer.setAnswerText(answerRequest.getAnswerText()); //sets answer text

        return answerRepository.save(answer); //saves it in database

    }


}

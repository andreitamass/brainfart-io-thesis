package com.brainfartiothesis.question;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    //Gets only active questions, Random shuffles them at random, and has a limit of getting only 10 questions
    @Query(value = "SELECT * FROM questions WHERE active = true ORDER BY RANDOM() LIMIT 10",
            nativeQuery = true)
    List<Question> findRandomQuestions(); //Returns questions as a list

    Optional<Question> findByQuestionText(String questionText);

}

package com.brainfartiothesis.answer;

import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;

@Service
public class AnswerValidationService {

    public String normalizeAnswer(String answer) { //takes user answer and returns it as normalized string
        if (answer == null) {
            throw new IllegalArgumentException("Answer must not be null"); //throws exception if answer is null
        }

        String normalizedAnswer = Normalizer.normalize(answer, Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT); //makes text to lowercase
        StringBuilder result = new StringBuilder(); //Makes stringbuilder

        normalizedAnswer.codePoints()
                .filter(Character::isLetterOrDigit) //Keeps only characters
                .forEach(result::appendCodePoint); //Puts every accepted character in Strinbuilder

        return result.toString(); //Makes stringbuilder a string and returns it
    }
}

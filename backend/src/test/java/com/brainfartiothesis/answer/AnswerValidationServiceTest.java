package com.brainfartiothesis.answer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnswerValidationServiceTest {

    private final AnswerValidationService answerValidationService = new AnswerValidationService();

    @Test
    void normalizeAnswerReturnsNormalizedOrdinaryText() {
        assertEquals("stockholm", answerValidationService.normalizeAnswer("Stockholm"));
    }

    @Test
    void normalizeAnswerIgnoresUppercaseAndLowercaseDifferences() {
        assertEquals("spiderman", answerValidationService.normalizeAnswer("SpIdErMaN"));
    }

    @Test
    void normalizeAnswerRemovesWhitespaceBetweenWords() {
        assertEquals("newyork", answerValidationService.normalizeAnswer("New York"));
    }

    @Test
    void normalizeAnswerRemovesWhitespaceAtTheBeginningAndEnd() {
        assertEquals("newyork", answerValidationService.normalizeAnswer(" \tNew York\n "));
    }

    @Test
    void normalizeAnswerRemovesHyphens() {
        assertEquals("spiderman", answerValidationService.normalizeAnswer("Spider-Man"));
    }

    @Test
    void normalizeAnswerRemovesPunctuation() {
        assertEquals("spiderman", answerValidationService.normalizeAnswer("Spider Man!"));
    }

    @Test
    void normalizeAnswerPreservesSwedishCharacters() {
        assertEquals("åäö", answerValidationService.normalizeAnswer("ÅÄÖ"));
    }

    @Test
    void normalizeAnswerReturnsEmptyTextWhenInputIsEmpty() {
        assertEquals("", answerValidationService.normalizeAnswer(""));
    }

    @Test
    void normalizeAnswerThrowsWhenInputIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> answerValidationService.normalizeAnswer(null));
    }
}


package com.brainfartiothesis.rarity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RarityServiceTest {

    private final RarityService rarityService = new RarityService();

    @Test
    void calculatePopularityIndexCombinesSeoAndWikiWeights() {
        assertEquals(68, rarityService.calculatePopularityIndex(80, 40));
    }

    @Test
    void calculatePopularityIndexThrowsWhenSeoIndexIsAbove100() {
        assertThrows(IllegalArgumentException.class,
                () -> rarityService.calculatePopularityIndex(150, 40));
    }

    @Test
    void calculatePopularityIndexThrowsWhenWikiIndexIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> rarityService.calculatePopularityIndex(80, -5));
    }

    @Test
    void calculateScoreReturns100PointsForPopularityIndex100() {
        assertEquals(100, rarityService.calculateScore(100));
    }

    @Test
    void calculateScoreReturns200PointsForPopularityIndex80() {
        assertEquals(200, rarityService.calculateScore(80));
    }

    @Test
    void calculateScoreReturns300PointsForPopularityIndex60() {
        assertEquals(300, rarityService.calculateScore(60));
    }

    @Test
    void calculateScoreReturns500PointsForPopularityIndex20() {
        assertEquals(500, rarityService.calculateScore(20));
    }

    @Test
    void calculateScoreReturns600PointsForPopularityIndex0() {
        assertEquals(600, rarityService.calculateScore(0));
    }

    @Test
    void calculateScoreThrowsWhenPopularityIndexIsAbove100() {
        assertThrows(IllegalArgumentException.class,
                () -> rarityService.calculateScore(150));
    }
}

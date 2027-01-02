package com.brainfartiothesis.rarity;

import org.springframework.stereotype.Service;

@Service
public class RarityService {

    public int calculateScore(int popularityIndex) {

        if (popularityIndex < 0 || popularityIndex > 100) {
            throw new IllegalArgumentException("Popularity index must be between 0 and 100");
        }

        return 100 + ((100 - popularityIndex) / 20) * 100; //calculates popularityindex to matchscore

    }

    // Converts pageviews into a relative popularity index within one comparison group.
    public int calculatePopularityIndexFromPageviews(long pageviews, long maxPageviews) {
        if (pageviews < 0 || maxPageviews < 0 || pageviews > maxPageviews) {
            throw new IllegalArgumentException("Pageviews must be between zero and the maximum pageviews");
        }
        if (maxPageviews == 0) {
            return 0;
        }
        return (int) Math.round((double) pageviews / maxPageviews * 100);
    }


}

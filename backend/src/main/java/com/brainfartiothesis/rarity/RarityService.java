package com.brainfartiothesis.rarity;

import org.springframework.stereotype.Service;

@Service
public class RarityService {

    public int calculatePopularityIndex(int seoIndex, int wikiIndex) { //Method to calculate popIndex, combines both apis

        if (seoIndex < 0 || seoIndex > 100) {
            throw new IllegalArgumentException("SEO index must be between 0 and 100");
        }

        if (wikiIndex < 0 || wikiIndex > 100) {
            throw new IllegalArgumentException("WIKI index must be between 0 and 100");
        }

        double seoResult = seoIndex * 0.7; //seo API is going to be 70% of the value
        double wikiResult = wikiIndex * 0.3; //wiki API is going to be 30% of the value

        double total = seoResult + wikiResult; //combining both results of both API into one

        return (int) Math.round(total); //rounding result to nearest integer, returns it to code that called it

    }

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

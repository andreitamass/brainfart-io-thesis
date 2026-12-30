package com.brainfartiothesis.rarity;

import org.springframework.stereotype.Service;

@Service
public class RarityService {

    public int calculatePopularityIndex(int seoIndex, int wikiIndex) { //Method to calculate popIndex

        double seoResult = seoIndex * 0.7; //seo API is going to be 70% of the value
        double wikiResult = wikiIndex * 0.3; //wiki API is going to be 30% of the value

        double total = seoResult + wikiResult; //combining both results of both API into one

        return (int) Math.round(total); //rounding result to nearest integer, returns it to code that called it
    }




}

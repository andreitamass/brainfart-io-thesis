package com.brainfartiothesis.questionbank;

import com.brainfartiothesis.answer.Answer;
import com.brainfartiothesis.answer.AnswerRepository;
import com.brainfartiothesis.question.Question;
import com.brainfartiothesis.question.QuestionRepository;
import com.brainfartiothesis.rarity.RarityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

@Service
public class QuestionBankService {

    //Constants
    private static final String QUESTION_TEXT = "Nämn ett land i Europa.";
    private static final String CATEGORY = "Geography";
    private static final int PERIOD_DAYS = 30;

    //Dependencies
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final WikidataService wikidataService;
    private final WikimediaPageviewsService pageviewsService;
    private final RarityService rarityService;

    //Constructor
    public QuestionBankService(QuestionRepository questionRepository,
                               AnswerRepository answerRepository,
                               WikidataService wikidataService,
                               WikimediaPageviewsService pageviewsService,
                               RarityService rarityService) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.wikidataService = wikidataService;
        this.pageviewsService = pageviewsService;
        this.rarityService = rarityService;
    }

    @Transactional
    public QuestionBankImportResult importEuropeanCountryQuestion() {
        var existingQuestion = questionRepository.findByQuestionText(QUESTION_TEXT); //Checks if question already exists
        if (existingQuestion.isPresent()) {
            Question question = existingQuestion.get(); //Checks if questions was found
            return new QuestionBankImportResult(question.getId(), question.getQuestionText(), //Gets Question object from optional
                    answerRepository.findByQuestion_Id(question.getId()).size(), true);
        }

        LocalDate end = LocalDate.now(ZoneOffset.UTC).minusDays(1); //The day before
        LocalDate start = end.minusDays(PERIOD_DAYS - 1L);
        List<CountryPageviews> availableCountries = new ArrayList<>(); //List with countries which we have views for
        for (String country : wikidataService.getEuropeanCountries()) { //Gets data for every country
            OptionalLong views = pageviewsService.getTotalPageviews(country, start, end);
            if (views.isPresent()) { //In case there is views create CPV object and add it to list
                availableCountries.add(new CountryPageviews(country, views.getAsLong()));
            }
        }

        if (availableCountries.isEmpty()) { //Checks if we have data
            throw new IllegalStateException("No European country has usable Wikimedia pageview data");
        }

        long maxPageviews = availableCountries.stream() //Get biggest view per page
                .mapToLong(CountryPageviews::pageviews)
                .max()
                .orElseThrow();

        //Creates question
        Question question = new Question(); //new question object
        question.setQuestionText(QUESTION_TEXT); //adds text
        question.setCategory(CATEGORY); //add category
        Question savedQuestion = questionRepository.save(question); //Save question in database

        for (CountryPageviews country : availableCountries) { //Looping through countries that has view data
            Answer answer = new Answer(); //New answer object
            answer.setAnswerText(country.name()); //put country name as answer text
            answer.setQuestion(savedQuestion); //connects answer to question
            answer.setPopularityIndex(rarityService.calculatePopularityIndexFromPageviews( //Counts popularity  in service
                    country.pageviews(), maxPageviews));
            answerRepository.save(answer); //Saves answer in database for every country
        }

        return new QuestionBankImportResult(savedQuestion.getId(), savedQuestion.getQuestionText(),
                availableCountries.size(), false); //returns a result
    }

    private record CountryPageviews(String name, long pageviews) { //Java-record to store data
    }
}

package com.brainfartiothesis.questionbank;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.OptionalLong;

@Service
public class WikimediaPageviewsService { //Show how many times Wiki pages has been shown

    private static final String PAGEVIEWS_URL = "https://wikimedia.org/api/rest_v1/metrics/pageviews/per-article/"
            + "{project}/{access}/{agent}/{article}/{granularity}/{start}/{end}"; //Saves API address with placeholder
    private static final DateTimeFormatter API_DATE = DateTimeFormatter.BASIC_ISO_DATE; //Formating date

    private final RestClient restClient; //Rest Client

    public WikimediaPageviewsService() { //Constructor with builder
        this(RestClient.builder());
    }

    WikimediaPageviewsService(RestClient.Builder restClientBuilder) { //HTTP-client with user agent
        this.restClient = restClientBuilder
                .defaultHeader("User-Agent", "BrainFartIoThesis/0.0.1 (Wikimedia Pageviews; educational project)")
                .build();
    }

    public OptionalLong getTotalPageviews(String articleTitle, LocalDate start, LocalDate end) { //Get page views, takes article, start and end date
        if (articleTitle == null || articleTitle.isBlank()) { //Checks if there is a article name
            return OptionalLong.empty(); //If its empty
        }
        if (start == null || end == null || end.isBefore(start)) { //checks date for views
            throw new IllegalArgumentException("The pageview period must have a start date before its end date");
        }

        String article = articleTitle.trim().replace(' ', '_'); //Preparing article name
        JsonNode response = restClient.get()//Sends request to Wikimedia
                .uri(PAGEVIEWS_URL, "en.wikipedia.org", "all-access", "user", article, "daily",
                        API_DATE.format(start), API_DATE.format(end)) //Filling URL placeholder
                .accept(MediaType.APPLICATION_JSON)
                .retrieve() //Get JSON answer
                .onStatus(HttpStatusCode::is4xxClientError, (request, responseMessage) -> { //HTTP handler
                    if (responseMessage.getStatusCode().value() != 404) { //Checks if its a 404 error
                        throw new IllegalStateException("Wikimedia Pageviews request failed: " //Exception if its another 4xx error
                                + responseMessage.getStatusCode());
                    }
                })
                .body(JsonNode.class); //Converting result to JsonNode

        //Checks result
        if (response == null || !response.path("items").isArray() || response.path("items").isEmpty()) {
            return OptionalLong.empty();
        }

        long total = 0; //variable to contain total page views
        for (JsonNode item : response.path("items")) {
            if (!item.has("views") || !item.path("views").canConvertToLong()) {
                return OptionalLong.empty();
            }
            total = Math.addExact(total, item.path("views").longValue());
        }
        return OptionalLong.of(total);
    }
}

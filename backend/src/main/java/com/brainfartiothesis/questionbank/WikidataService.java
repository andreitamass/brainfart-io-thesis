package com.brainfartiothesis.questionbank;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

@Service
public class WikidataService {

    private final RestClient restClient; //Spring class that can send HTTP request and client

    public WikidataService() {
        this.restClient = RestClient.builder()
                .defaultHeader(HttpHeaders.USER_AGENT, "BrainFartIoThesis/0.0.1") //User agent
                .build(); //Creates an identified HTTP client
    }

    public List<String> getEuropeanCountries() { //Method to get countries

        //SPARQL to search for countries and get 10 results
        String sparqlQuery = """ 
            SELECT ?countryLabel
            WHERE {
                ?country wdt:P31 wd:Q6256.
                ?country wdt:P30 wd:Q46.
                SERVICE wikibase:label {
                    bd:serviceParam wikibase:language "en".
                }
            }
            LIMIT 10
            """;

        JsonNode response = restClient.get() //HTTP Request GET
                .uri(uriBuilder -> uriBuilder //Building address to Wikidata SPARQL API
                        .scheme("https")
                        .host("query.wikidata.org")
                        .path("/sparql")
                        .queryParam("query", "{query}") //SPARQL request as an encoded URI variable
                        .queryParam("format", "json") //Requesting formating to JSON
                        .build(sparqlQuery))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JsonNode.class); //Formating JSON to JsonNode Object

        List<String> countries = new ArrayList<>(); //Creating empty list

        JsonNode bindings = response.path("results").path("bindings"); //Finding result in JSON

        for (JsonNode binding : bindings) { //Looping thru result
            String countryName = binding.path("countryLabel").path("value").asText();
            countries.add(countryName);
        }

        return countries; //Returning all found countries
    }

}

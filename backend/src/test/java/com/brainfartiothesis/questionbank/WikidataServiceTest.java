package com.brainfartiothesis.questionbank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class WikidataServiceTest {

    private final WikidataService wikidataService = new WikidataService();

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void getEuropeanCountriesReturnsNonEmptyListOfValidCountryNames() {
        List<String> countries = getCountriesOrFail();

        assertNotNull(countries, "Wikidata should return a country list");
        assertFalse(countries.isEmpty(), "Wikidata should return at least one European country");
        assertTrue(countries.stream().allMatch(this::isValidCountryName),
                "Each result should be a readable country name: " + countries);
    }

    private List<String> getCountriesOrFail() {
        try {
            return wikidataService.getEuropeanCountries();
        } catch (RestClientException exception) {
            return fail(
                    "This integration test requires internet access and an available Wikidata SPARQL API.",
                    exception
            );
        }
    }

    private boolean isValidCountryName(String countryName) {
        return countryName != null
                && countryName.matches("[\\p{L}][\\p{L}\\p{M} .’'()\\-]*");
    }
}

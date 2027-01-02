package com.brainfartiothesis.questionbank;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class WikimediaPageviewsServiceTest {

    @Test
    void getTotalPageviewsUsesEnglishWikipediaAndSumsTheRequestedDailyPeriod() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        WikimediaPageviewsService service = new WikimediaPageviewsService(builder);

        server.expect(requestTo("https://wikimedia.org/api/rest_v1/metrics/pageviews/per-article/"
                        + "en.wikipedia.org/all-access/user/United_States/daily/20260101/20260130"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"items":[{"views":123},{"views":456}]}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));

        assertEquals(OptionalLong.of(579), service.getTotalPageviews("United States",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 30)));
        server.verify();
    }

    @Test
    void getTotalPageviewsReturnsEmptyWhenWikipediaHasNoPageviewData() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        WikimediaPageviewsService service = new WikimediaPageviewsService(builder);
        server.expect(requestTo("https://wikimedia.org/api/rest_v1/metrics/pageviews/per-article/"
                        + "en.wikipedia.org/all-access/user/Not_A_Real_Article/daily/20260101/20260130"))
                .andRespond(withSuccess("{\"items\":[]}", org.springframework.http.MediaType.APPLICATION_JSON));

        assertEquals(OptionalLong.empty(), service.getTotalPageviews("Not A Real Article",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 30)));
        server.verify();
    }

    @Test
    void getTotalPageviewsTreatsMissingWikipediaArticleAsUnavailable() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        WikimediaPageviewsService service = new WikimediaPageviewsService(builder);
        server.expect(requestTo("https://wikimedia.org/api/rest_v1/metrics/pageviews/per-article/"
                        + "en.wikipedia.org/all-access/user/No_Page/daily/20260101/20260130"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertEquals(OptionalLong.empty(), service.getTotalPageviews("No Page",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 30)));
        server.verify();
    }
}

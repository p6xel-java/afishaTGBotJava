package com.example.telegramAfishaBot.client;

import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AfishaApiClientTest {

    private MockRestServiceServer server;

    private AfishaApiClient apiClient;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8080");
        server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        AfishaHttpClient httpClient = factory.createClient(AfishaHttpClient.class);
        apiClient = new AfishaApiClient(httpClient);
    }

    @Test
    void returnsEventsFromApi() {

        server.expect(requestTo("http://localhost:8080/api/v1/events"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("""
                                [
                                    {
                                        "id": 1,
                                        "title": "Концерт",
                                        "venue": "Санкт-Петербург",
                                        "price": 1500,
                                        "startDateTime":
                                            "2026-12-15T19:30:00"
                                    }
                                ]
                                """,
                                MediaType.APPLICATION_JSON));

        List<EventResponseDto> events = apiClient.getAllEvents();
        assertEquals(1, events.size());
        EventResponseDto event = events.get(0);

        assertAll(
                () -> assertEquals(1L, event.getId()),
                () -> assertEquals("Концерт", event.getTitle()),
                () -> assertEquals(new BigDecimal("1500"), event.getPrice()),
                () -> assertNotNull(event.getStartDateTime()));

        server.verify();
    }

    @Test
    void returnsEmptyEventList() {

        server.expect(requestTo("http://localhost:8080/api/v1/events")).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        assertTrue(apiClient.getAllEvents().isEmpty());
        server.verify();
    }

    @Test
    void returnsEventById() {

        server.expect(
                requestTo("http://localhost:8080/api/v1/events/15"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("""
                                {
                                    "id": 15,
                                    "title": "Выставка",
                                    "price": 0
                                }
                                """,
                                MediaType.APPLICATION_JSON));

        EventResponseDto event = apiClient.getEventById(15L);
        assertEquals(15L, event.getId());
        assertEquals("Выставка", event.getTitle());
        server.verify();
    }

    @Test
    void handlesEventNotFound() {

        server.expect(requestTo("http://localhost:8080/api/v1/events/999")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        AfishaApiException exception = assertThrows(AfishaApiException.class, () -> apiClient.getEventById(999L));
        assertEquals(404, exception.getStatusCode());
        server.verify();
    }

    @Test
    void handlesInternalServerError() {

        server.expect(requestTo("http://localhost:8080/api/v1/events")).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        AfishaApiException exception = assertThrows(AfishaApiException.class, apiClient::getAllEvents);
        assertEquals(500, exception.getStatusCode());
        server.verify();
    }

    @Test
    void rejectsEmptyResponseBody() {

        server.expect(requestTo("http://localhost:8080/api/v1/events")).andRespond(withSuccess("", MediaType.APPLICATION_JSON));
        AfishaApiException exception = assertThrows(AfishaApiException.class, apiClient::getAllEvents);
        assertEquals(502, exception.getStatusCode());

        server.verify();
    }

    @Test
    void handlesInvalidJsonResponse() {

        server.expect(requestTo("http://localhost:8080/api/v1/events")).andRespond(withSuccess("{invalid json}", MediaType.APPLICATION_JSON));
        AfishaApiException exception = assertThrows(AfishaApiException.class, apiClient::getAllEvents);
        assertEquals(502, exception.getStatusCode());
        server.verify();
    }
}
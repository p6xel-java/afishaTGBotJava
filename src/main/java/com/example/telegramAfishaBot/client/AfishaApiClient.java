package com.example.telegramAfishaBot.client;

import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class AfishaApiClient {

    private final AfishaHttpClient httpClient;

    public List<EventResponseDto> getAllEvents() {
        return execute(httpClient::getAllEvents);
    }

    public EventResponseDto getEventById(Long eventId) {
        return execute(() -> httpClient.getEventById(eventId));
    }

    private <T> T execute(Supplier<T> request) {

        try {
            return requireBody(request.get());
        } catch (RestClientResponseException exception) {
            int statusCode = exception.getStatusCode().value();
            log.warn("Afisha API returned HTTP status: {}", statusCode);

            throw new AfishaApiException("Afisha API request failed", statusCode, exception);

        } catch (ResourceAccessException exception) {

            log.warn("Afisha API is unavailable. Error type: {}", exception.getClass().getSimpleName());

            throw new AfishaApiException("Afisha API is unavailable", 503, exception);

        } catch (RestClientException exception) {

            log.warn("Invalid Afisha API response. Error type: {}", exception.getClass().getSimpleName());

            throw new AfishaApiException("Invalid Afisha API response", 502, exception);
        }
    }

    private <T> T requireBody(T body) {

        if (body == null) {

            throw new AfishaApiException("Afisha API returned an empty response", 502);
        }

        return body;
    }
}
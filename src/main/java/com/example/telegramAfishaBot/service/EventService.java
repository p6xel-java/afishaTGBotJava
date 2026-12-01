package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.client.AfishaApiClient;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EventService {

    private final AfishaApiClient apiClient;

    @Value("${afisha.events.zone}")
    private String eventZone;

    public List<EventResponseDto> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of(eventZone));

        return apiClient.getAllEvents().stream()
                .filter(Objects::nonNull)
                .filter(event -> event.getId() != null)
                .filter(event -> event.getStartDateTime() != null)
                .filter(event -> event.getStartDateTime().isAfter(now))
                .sorted(Comparator.comparing(EventResponseDto::getStartDateTime).thenComparing(EventResponseDto::getId))
                .toList();
    }


    public EventResponseDto getEventById(Long eventId) {
        if (eventId == null || eventId <= 0) {
            throw new IllegalStateException("Ивент ID должно быть положительным числом");
        }
        return apiClient.getEventById(eventId);
    }

    public List<EventResponseDto> search(String query) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Запрос не должен быть пустым");
        }

        String normalizedQuery = normalize(query);

        return getUpcomingEvents()
                .stream()
                .filter(event -> contains(event.getTitle(), normalizedQuery) || contains(event.getDescription(), normalizedQuery) || contains(event.getVenue(), normalizedQuery))
                .toList();
    }

    private boolean contains(String value, String query) {

        return value != null && normalize(value).contains(query);
    }

    private String normalize(String value) {

        return value.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

}

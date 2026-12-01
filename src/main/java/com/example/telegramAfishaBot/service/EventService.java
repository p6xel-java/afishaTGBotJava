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
                .filter(event -> event.getStartDateTime() != null)
                .filter(event -> event.getStartDateTime().isAfter(now))
                .sorted(Comparator.comparing(EventResponseDto::getStartDateTime))
                .toList();
    }


    public EventResponseDto getEventById(Long eventId) {
        if (eventId == null || eventId <= 0) {
            throw new IllegalStateException("Ивент ID должно быть положительным числом");
        }
        return apiClient.getEventById(eventId);
    }

}

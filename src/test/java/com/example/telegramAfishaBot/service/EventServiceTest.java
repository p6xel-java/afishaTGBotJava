package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.client.AfishaApiClient;
import com.example.telegramAfishaBot.dto.EventResponseDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private AfishaApiClient apiClient;

    @InjectMocks
    private EventService eventService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(eventService, "eventZone", "Europe/Moscow");
    }

    @Test
    void returnsOnlyUpcomingEvents() {

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Moscow"));
        EventResponseDto pastEvent = createEvent(1L, now.minusDays(1));
        EventResponseDto futureEvent = createEvent(2L, now.plusDays(1));
        when(apiClient.getAllEvents()).thenReturn(List.of(pastEvent, futureEvent));

        List<EventResponseDto> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getId());
    }

    @Test
    void sortsEventsByStartDateTime() {

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Moscow"));
        EventResponseDto first = createEvent(1L, now.plusDays(1));
        EventResponseDto second = createEvent(2L, now.plusDays(2));
        EventResponseDto third = createEvent(3L, now.plusDays(3));

        when(apiClient.getAllEvents()).thenReturn(List.of(third, first, second));
        List<Long> ids = eventService.getUpcomingEvents().stream().map(EventResponseDto::getId).toList();
        assertEquals(List.of(1L, 2L, 3L), ids);
    }

    @Test
    void ignoresEventsWithoutStartDateTime() {

        EventResponseDto event = createEvent(1L, null);
        when(apiClient.getAllEvents()).thenReturn(List.of(event));
        assertTrue(eventService.getUpcomingEvents().isEmpty());
    }

    @Test
    void returnsEventById() {

        EventResponseDto event = EventResponseDto.builder().id(15L).title("Концерт").build();
        when(apiClient.getEventById(15L)).thenReturn(event);
        assertSame(event, eventService.getEventById(15L));
        verify(apiClient).getEventById(15L);
    }

    private EventResponseDto createEvent(Long id, LocalDateTime startDateTime) {

        return EventResponseDto.builder()
                .id(id)
                .title("Тестовое мероприятие")
                .startDateTime(startDateTime)
                .build();
    }

    @Test
    void searchesEventsIgnoringCase() {

        EventResponseDto event = createEvent(1L, LocalDateTime.now().plusDays(2));
        event.setTitle("Джазовый концерт");
        when(apiClient.getAllEvents()).thenReturn(List.of(event));
        assertEquals(1, eventService.search("ДЖАЗ").size());
    }

    @Test
    void searchesEventsByVenue() {

        EventResponseDto event = createEvent(1L, LocalDateTime.now().plusDays(2));
        event.setVenue("Эрмитаж");
        when(apiClient.getAllEvents()).thenReturn(List.of(event));
        assertEquals(1, eventService.search("эрмитаж").size());
    }

    @Test
    void searchesEventsByDescription() {
        EventResponseDto event = createEvent(1L, LocalDateTime.now().plusDays(2));
        event.setDescription("Выставка современной живописи");
        when(apiClient.getAllEvents()).thenReturn(List.of(event));
        assertEquals(1, eventService.search("живописи").size());
    }

    @Test
    void treatsYoAndYeEqually() {
        EventResponseDto event = createEvent(1L, LocalDateTime.now().plusDays(2));
        event.setTitle("Новогодняя ёлка");
        when(apiClient.getAllEvents()).thenReturn(List.of(event));
        assertEquals(1, eventService.search("елка").size());
    }

    @Test
    void rejectsBlankSearchQuery() {
        assertThrows(IllegalArgumentException.class, () -> eventService.search("   "));
        verifyNoInteractions(apiClient);
    }
}
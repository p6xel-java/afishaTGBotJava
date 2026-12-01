package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.service.EventService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventsCommandTest {

    @Mock
    private EventService eventService;

    private EventsCommand eventsCommand;

    @BeforeEach
    void setUp() {
        eventsCommand = new EventsCommand(eventService, new EventFormatter());
        ReflectionTestUtils.setField(eventsCommand, "displayLimit", 5);
    }

    @Test
    void returnsUpcomingEvents() {

        EventResponseDto event = EventResponseDto.builder().id(1L).title("Концерт").build();
        when(eventService.getUpcomingEvents()).thenReturn(List.of(event));
        BotResponse response = eventsCommand.execute("");

        assertTrue(response.getText().contains("Концерт"));
        assertTrue(response.getText().contains("/event 1"));
    }

    @Test
    void handlesEmptyEventList() {
        when(eventService.getUpcomingEvents()).thenReturn(List.of());
        BotResponse response = eventsCommand.execute("");

        assertEquals("Ближайших мероприятий пока нет", response.getText());
    }

    @Test
    void handlesUnavailableApi() {

        when(eventService.getUpcomingEvents()).thenThrow(new AfishaApiException("Service unavailable", 503));
        BotResponse response = eventsCommand.execute("");
        assertTrue(response.getText().contains("Не удалось загрузить"));
    }

    @Test
    void respectsDisplayLimit() {

        ReflectionTestUtils.setField(eventsCommand, "displayLimit", 1);
        EventResponseDto first = EventResponseDto.builder().id(1L).title("Концерт").build();
        EventResponseDto second = EventResponseDto.builder().id(2L).title("Выставка").build();
        when(eventService.getUpcomingEvents()).thenReturn(List.of(first, second));
        BotResponse response = eventsCommand.execute("");
        assertTrue(response.getText().contains("Концерт"));
        assertFalse(response.getText().contains("Выставка"));
        assertTrue(response.getText().contains("Показано мероприятий: 1 из 2"));
    }
}
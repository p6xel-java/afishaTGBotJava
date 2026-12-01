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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventCommandTest {

    @Mock
    private EventService eventService;

    private EventCommand eventCommand;

    @BeforeEach
    void setUp() {
        eventCommand = new EventCommand(eventService, new EventFormatter());
    }

    @Test
    void returnsEventDetails() {

        EventResponseDto event = EventResponseDto.builder().id(15L).title("Концерт").build();
        when(eventService.getEventById(15L)).thenReturn(event);
        BotResponse response = eventCommand.execute(23,"15");
        assertTrue(response.getText().contains("Концерт"));
        assertTrue(response.isShowKeyboard());
        assertFalse(response.isShowPhoto());
        verify(eventService).getEventById(15L);
    }

    @Test
    void rejectsMissingArguments() {

        BotResponse response = eventCommand.execute(23,"");
        assertTrue(response.getText().contains("Укажи ID мероприятия"));
        verifyNoInteractions(eventService);
    }



    @Test
    void handlesEventNotFound() {
        when(eventService.getEventById(999L)).thenThrow(new AfishaApiException("Not found", 404));
        BotResponse response = eventCommand.execute(23,"999");
        assertEquals("Мероприятие не найдено.", response.getText());
    }

    @Test
    void handlesUnavailableApi() {

        when(eventService.getEventById(15L)).thenThrow(new AfishaApiException("Service unavailable", 503));
        BotResponse response = eventCommand.execute(23, "15");
        assertTrue(response.getText().contains("Не удалось загрузить"));
    }
}
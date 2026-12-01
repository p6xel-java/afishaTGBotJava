package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.service.CatalogService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventsCommandTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private EventsCommand eventsCommand;

    private static final long CHAT_ID = 100L;

    @Test
    void returnsCatalogResponse() {

        BotResponse expected = new BotResponse("Ближайшие мероприятия", false, false);

        when(catalogService.openCatalog(CHAT_ID)).thenReturn(expected);
        assertSame(expected, eventsCommand.execute(CHAT_ID, ""));
        verify(catalogService).openCatalog(CHAT_ID);
    }

    @Test
    void handlesUnavailableApi() {

        when(catalogService.openCatalog(CHAT_ID)).thenThrow(new AfishaApiException("Unavailable", 503));

        BotResponse response = eventsCommand.execute(CHAT_ID, "");

        assertTrue(response.getText().contains("Не удалось загрузить"));
    }
}
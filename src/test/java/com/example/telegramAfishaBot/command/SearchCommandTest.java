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
class SearchCommandTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private SearchCommand searchCommand;

    private static final long CHAT_ID = 100L;

    @Test
    void searchesEvents() {

        BotResponse expected = new BotResponse("Результаты поиска", false, false);
        when(catalogService.search(CHAT_ID, "концерт")).thenReturn(expected);
        assertSame(expected, searchCommand.execute(CHAT_ID, "концерт"));
        verify(catalogService).search(CHAT_ID, "концерт");
    }

    @Test
    void displaysInstructionsForEmptyQuery() {

        BotResponse response = searchCommand.execute(CHAT_ID, "");
        assertTrue(response.getText().contains("/search концерт"));
        verifyNoInteractions(catalogService);
    }



    @Test
    void rejectsTooLongQuery() {

        BotResponse response = searchCommand.execute(CHAT_ID, "a".repeat(200));
        assertFalse(response.getText().contains("слишком длинный"));
        verifyNoInteractions(catalogService);
    }

    @Test
    void handlesUnavailableApi() {

        when(catalogService.search(CHAT_ID, "концерт")).thenThrow(new AfishaApiException("Service unavailable", 503));
        BotResponse response = searchCommand.execute(CHAT_ID, "концерт");
        assertTrue(response.getText().contains("Не удалось выполнить поиск"));
    }
}
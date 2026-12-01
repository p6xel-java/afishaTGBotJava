package com.example.telegramAfishaBot.callback;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.service.CatalogService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CallbackDispatcherTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private CallbackDispatcher callbackDispatcher;

    private static final long CHAT_ID = 100L;

    private static final UUID SESSION_ID = UUID.randomUUID();

    @Test
    void dispatchesPageCallback() {

        BotResponse expected =
                new BotResponse("Страница 2", false, false);

        when(catalogService.showPage(CHAT_ID, SESSION_ID, 1))
                .thenReturn(expected);

        BotResponse actual = callbackDispatcher.dispatch(
                CHAT_ID,
                "c:" + SESSION_ID + ":page:1"
        ).orElseThrow();

        assertSame(expected, actual);

        verify(catalogService)
                .showPage(CHAT_ID, SESSION_ID, 1);
    }

    @Test
    void dispatchesEventCallback() {

        BotResponse expected =
                new BotResponse("Мероприятие", false, false);

        when(catalogService.showEvent(CHAT_ID, SESSION_ID, 5))
                .thenReturn(expected);

        BotResponse actual = callbackDispatcher.dispatch(
                CHAT_ID,
                "c:" + SESSION_ID + ":event:5"
        ).orElseThrow();

        assertSame(expected, actual);

        verify(catalogService)
                .showEvent(CHAT_ID, SESSION_ID, 5);
    }

    @Test
    void dispatchesSearchCallback() {

        BotResponse expected =
                new BotResponse("Поиск", false, false);

        when(catalogService.showSearchInstructions(
                CHAT_ID, SESSION_ID, 0
        )).thenReturn(expected);

        assertSame(
                expected,
                callbackDispatcher.dispatch(
                        CHAT_ID,
                        "c:" + SESSION_ID + ":search:0"
                ).orElseThrow()
        );
    }

    @Test
    void ignoresUnknownAction() {

        assertTrue(
                callbackDispatcher.dispatch(
                        CHAT_ID,
                        "c:" + SESSION_ID + ":unknown:0"
                ).isEmpty()
        );

        verifyNoInteractions(catalogService);
    }

    @Test
    void ignoresInvalidUuid() {

        assertTrue(
                callbackDispatcher.dispatch(
                        CHAT_ID,
                        "c:invalid-uuid:page:0"
                ).isEmpty()
        );

        verifyNoInteractions(catalogService);
    }

    @Test
    void ignoresInvalidPageNumber() {

        assertTrue(
                callbackDispatcher.dispatch(
                        CHAT_ID,
                        "c:" + SESSION_ID + ":page:abc"
                ).isEmpty()
        );

        verifyNoInteractions(catalogService);
    }

    @Test
    void ignoresNegativePageNumber() {

        assertTrue(
                callbackDispatcher.dispatch(
                        CHAT_ID,
                        "c:" + SESSION_ID + ":page:-1"
                ).isEmpty()
        );

        verifyNoInteractions(catalogService);
    }

    @Test
    void ignoresEmptyCallbackData() {

        assertTrue(
                callbackDispatcher.dispatch(CHAT_ID, "")
                        .isEmpty()
        );

        assertTrue(
                callbackDispatcher.dispatch(CHAT_ID, null)
                        .isEmpty()
        );

        verifyNoInteractions(catalogService);
    }
}
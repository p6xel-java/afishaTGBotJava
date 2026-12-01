package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.EventPage;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;
import com.example.telegramAfishaBot.repository.CatalogSessionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private EventService eventService;

    private CatalogService catalogService;

    private CatalogSessionRepository repository;

    @BeforeEach
    void setUp() {

        repository = new CatalogSessionRepository(
                Duration.ofMinutes(15),
                500
        );

        catalogService = new CatalogService(
                eventService,
                repository,
                new EventFormatter(),
                new KeyboardFactory()
        );

        ReflectionTestUtils.setField(
                catalogService,
                "pageSize",
                5
        );
    }

    @Test
    void returnsFirstPage() {

        EventPage page = catalogService.paginate(
                createEvents(12),
                0
        );

        assertEquals(5, page.getEvents().size());
        assertEquals(3, page.getTotalPages());
        assertEquals(12, page.getTotalEvents());

        assertFalse(page.hasPreviuos());
        assertTrue(page.hasNext());
    }

    @Test
    void returnsSecondPage() {

        EventPage page = catalogService.paginate(
                createEvents(12),
                1
        );

        assertEquals(5, page.getEvents().size());

        assertEquals(
                6L,
                page.getEvents().get(0).getId()
        );

        assertTrue(page.hasPreviuos());
        assertTrue(page.hasNext());
    }

    @Test
    void returnsLastPage() {

        EventPage page = catalogService.paginate(
                createEvents(12),
                2
        );

        assertEquals(2, page.getEvents().size());

        assertEquals(
                11L,
                page.getEvents().get(0).getId()
        );

        assertTrue(page.hasPreviuos());
        assertFalse(page.hasNext());
    }

    @Test
    void handlesExactlyFullPages() {

        EventPage page = catalogService.paginate(
                createEvents(10),
                1
        );

        assertEquals(2, page.getTotalPages());
        assertEquals(5, page.getEvents().size());
        assertFalse(page.hasNext());
    }

    @Test
    void clampsInvalidPageNumber() {

        EventPage page = catalogService.paginate(
                createEvents(12),
                100
        );

        assertEquals(2, page.getPage());
    }

    @Test
    void clampsNegativePageNumber() {

        EventPage page = catalogService.paginate(
                createEvents(12),
                -1
        );

        assertEquals(0, page.getPage());
    }

    @Test
    void handlesEmptyPagination() {

        EventPage page = catalogService.paginate(
                List.of(),
                0
        );

        assertTrue(page.getEvents().isEmpty());
        assertFalse(page.hasPreviuos());
        assertFalse(page.hasNext());
    }

    @Test
    void opensCatalogWithInlineKeyboard() {

        when(eventService.getUpcomingEvents())
                .thenReturn(createEvents(12));

        BotResponse response =
                catalogService.openCatalog(100L);

        assertTrue(response.getText().contains("Страница 1 из 3"));
        assertNotNull(response.isShowKeyboard());
        assertFalse(response.isShowPhoto());
    }

    @Test
    void handlesEmptyCatalog() {

        when(eventService.getUpcomingEvents())
                .thenReturn(List.of());

        BotResponse response =
                catalogService.openCatalog(100L);

        assertEquals(
                "Ближайших мероприятий пока нет.",
                response.getText()
        );
    }

    @Test
    void handlesUnknownCatalogSession() {

        BotResponse response = catalogService.showPage(
                100L,
                UUID.randomUUID(),
                0
        );

        assertTrue(
                response.getText().contains("больше не доступен")
        );
    }

    @Test
    void displaysEventFromSelectedPage() {

        var session = repository.create(
                100L,
                "концерт",
                createEvents(12)
        );

        BotResponse response = catalogService.showEvent(
                100L,
                session.getId(),
                6
        );

        assertTrue(
                response.getText().contains("Мероприятие 7")
        );

        String callbackData = response.getInlineKeyboard()
                .getKeyboard()
                .get(0)
                .get(0)
                .getCallbackData();

        assertEquals(
                "c:" + session.getId() + ":page:1",
                callbackData
        );
    }

    @Test
    void rejectsInvalidEventIndex() {

        var session = repository.create(
                100L,
                "",
                createEvents(5)
        );

        BotResponse response = catalogService.showEvent(
                100L,
                session.getId(),
                100
        );

        assertTrue(
                response.getText().contains("Мероприятие не найдено")
        );
    }

    private List<EventResponseDto> createEvents(int count) {

        return IntStream.rangeClosed(1, count)
                .mapToObj(index ->
                        EventResponseDto.builder()
                                .id((long) index)
                                .title("Мероприятие " + index)
                                .build()
                )
                .toList();
    }
}
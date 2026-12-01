package com.example.telegramAfishaBot.repository;

import com.example.telegramAfishaBot.dto.CatalogSession;
import com.example.telegramAfishaBot.dto.EventResponseDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CatalogSessionRepositoryTest {

    private CatalogSessionRepository repository;

    @BeforeEach
    void setUp() {

        repository = new CatalogSessionRepository(
                Duration.ofMinutes(15),
                500
        );
    }

    @Test
    void createsCatalogSession() {

        CatalogSession session = repository.create(
                100L,
                "концерт",
                List.of()
        );

        assertAll(
                () -> assertNotNull(session.getId()),
                () -> assertEquals(100L, session.getChatId()),
                () -> assertEquals("концерт", session.getQuery()),
                () -> assertNotNull(session.getExpiresAt())
        );
    }

    @Test
    void returnsSessionForItsOwner() {

        CatalogSession session = repository.create(
                100L,
                "",
                List.of()
        );

        assertTrue(
                repository.find(session.getId(), 100L)
                        .isPresent()
        );
    }

    @Test
    void doesNotReturnSessionForAnotherUser() {

        CatalogSession session = repository.create(
                100L,
                "",
                List.of()
        );

        assertTrue(
                repository.find(session.getId(), 200L)
                        .isEmpty()
        );
    }

    @Test
    void returnsEmptyForUnknownSession() {

        assertTrue(
                repository.find(UUID.randomUUID(), 100L)
                        .isEmpty()
        );
    }

    @Test
    void createsIndependentSessionsForSameUser() {

        CatalogSession first = repository.create(
                100L,
                "концерт",
                List.of()
        );

        CatalogSession second = repository.create(
                100L,
                "выставка",
                List.of()
        );

        assertNotEquals(first.getId(), second.getId());

        assertTrue(
                repository.find(first.getId(), 100L).isPresent()
        );

        assertTrue(
                repository.find(second.getId(), 100L).isPresent()
        );
    }

    @Test
    void removesOldestSessionWhenLimitIsReached() {

        CatalogSessionRepository limitedRepository =
                new CatalogSessionRepository(
                        Duration.ofMinutes(15),
                        1
                );

        CatalogSession first = limitedRepository.create(
                100L, "", List.of()
        );

        CatalogSession second = limitedRepository.create(
                200L, "", List.of()
        );

        assertTrue(
                limitedRepository.find(first.getId(), 100L)
                        .isEmpty()
        );

        assertTrue(
                limitedRepository.find(second.getId(), 200L)
                        .isPresent()
        );
    }

    @Test
    void copiesEventListWhenCreatingSession() {

        List<EventResponseDto> events = new ArrayList<>();

        events.add(
                EventResponseDto.builder()
                        .id(1L)
                        .build()
        );

        CatalogSession session =
                repository.create(100L, "", events);

        events.clear();

        assertEquals(1, session.getEvents().size());
    }

    @Test
    void rejectsInvalidConfiguration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new CatalogSessionRepository(
                        Duration.ZERO,
                        500
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new CatalogSessionRepository(
                        Duration.ofMinutes(15),
                        0
                )
        );
    }
}
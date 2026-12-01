package com.example.telegramAfishaBot.formatter;

import com.example.telegramAfishaBot.dto.EventResponseDto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventFormatterTest {

    private final EventFormatter formatter =
            new EventFormatter();

    @Test
    void formatsPaidEvent() {

        EventResponseDto event = EventResponseDto.builder().id(15L).title("Концерт").price(new BigDecimal("1500.00")).startDateTime(LocalDateTime.of(2026, 12, 15, 19, 30)).build();
        String result = formatter.formatShort(event);
        assertTrue(result.contains("Концерт"));
        assertTrue(result.contains("1500 ₽"));
        assertTrue(result.contains("/event 15"));
    }

    @Test
    void formatsFreeEvent() {

        EventResponseDto event = EventResponseDto.builder().id(1L).title("Выставка").price(BigDecimal.ZERO).build();
        assertTrue(formatter.formatShort(event).contains("Бесплатно"));
    }

    @Test
    void handlesMissingFields() {

        EventResponseDto event = EventResponseDto.builder().id(1L).build();

        String result = formatter.formatDetails(event);

        assertTrue(result.contains("Без названия"));
        assertTrue(result.contains("Уточняется"));
        assertTrue(result.contains("Описание отсутствует"));
    }

    @Test
    void limitsLongDescriptions() {

        EventResponseDto event = EventResponseDto.builder().id(1L).title("Концерт").description("A".repeat(10000)).build();
        String result = formatter.formatDetails(event);
        assertTrue(result.length() < 4096);
        assertTrue(result.contains("…"));
    }
}
package com.example.telegramAfishaBot.formatter;

import com.example.telegramAfishaBot.dto.EventResponseDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class EventFormatter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm", Locale.forLanguageTag("ru-RU"));

    public String formatShort(EventResponseDto event) {
        return """
                🎭 %s
                📅 %s
                💳 %s

                Подробнее: /event %d
                """.formatted(normalizeText(event.getTitle(), "Без названия", 180), formatDate(event.getStartDateTime()), formatPrice(event.getPrice()), event.getId());
    }

    public String formatDetails(EventResponseDto event) {

        return """
                🎭 %s

                📅 Дата: %s
                📍 Место: %s
                💳 Стоимость: %s

                📝 Описание:

                %s

                ID мероприятия: %d
                """.formatted(normalizeText(event.getTitle(), "Без названия", 200), formatDate(event.getStartDateTime()), normalizeText(event.getVenue(), "Уточняется", 300), formatPrice(event.getPrice()), normalizeText(event.getDescription(), "Описание отсутствует", 2500), event.getId());
    }

    private String formatDate(LocalDateTime dateTime) {

        return dateTime == null ? "Уточняется" : dateTime.format(DATE_FORMATTER);
    }

    private String formatPrice(BigDecimal price) {

        if (price == null) {
            return "Уточняется";
        }

        if (price.signum() == 0) {
            return "Бесплатно";
        }

        return price.stripTrailingZeros().toPlainString() + " ₽";
    }

    private String normalizeText(String value, String defaultValue, int maxLength) {

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        String result = value.strip();

        int codePointCount = result.codePointCount(0, result.length());

        if (codePointCount <= maxLength) {
            return result;
        }

        int endIndex = result.offsetByCodePoints(0, maxLength - 1);

        return result.substring(0, endIndex) + "…";
    }

    public String formatCatalogItem(EventResponseDto event) {

        return """
            🎭 %s
            📅 %s
            💳 %s
            """.formatted(normalizeText(event.getTitle(), "Без названия", 180), formatDate(event.getStartDateTime()), formatPrice(event.getPrice()));
    }
}

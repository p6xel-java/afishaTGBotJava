package com.example.telegramAfishaBot.callback;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CallbackDispatcher {

    private final CatalogService catalogService;

    public Optional<BotResponse> dispatch(long chatId, String callbackData) {
        if (callbackData == null || callbackData.isBlank()) {
            return Optional.empty();
        }

        String[] parts = callbackData.split(":", -1);
        if (parts.length != 4 || !"c".equals(parts[0])) {
            return Optional.empty();
        }

        UUID sessionId;
        int value;

        try {
            sessionId = UUID.fromString(parts[1]);
            value = Integer.parseInt(parts[3]);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        if (value < 0) {
            return Optional.empty();
        }

        switch (parts[2]) {
            case "page":
                return Optional.of(catalogService.showPage(chatId, sessionId, value));
            case "event":
                return Optional.of(catalogService.showEvent(chatId, sessionId, value));
            case "search":
                return Optional.of(catalogService.showSearchInstructions(chatId, sessionId, value));
            default:
                return Optional.empty();
        }
    }
}

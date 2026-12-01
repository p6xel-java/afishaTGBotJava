package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SearchCommand implements BotCommand{

    private final CatalogService catalogService;

    private static final int MAX_QUERY_LENGTH = 100;

    @Override
    public String getCommand() {
        return "/search";
    }

    @Override
    public BotResponse execute(long chatId, String args) {

        if (args == null || args.isBlank()) {
            return new BotResponse(
                    """
                    🔍 Поиск мероприятий

                    Введи название мероприятия
                    или место его проведения.

                    Примеры:

                    /search концерт
                    /search выставка
                    /search Эрмитаж
                    """,
                    true,
                    false
            );
        }

        String query = args.strip();
        if (query.length() > MAX_QUERY_LENGTH) {
            return new BotResponse("Поисковой запрос слишком большой", true, false);
        }

        try {
            return catalogService.search(chatId, args);
        } catch (AfishaApiException e) {
            return new BotResponse("Не удалось выполнить поиск. Повторити попытку позже", true, false);
        }
    }
}

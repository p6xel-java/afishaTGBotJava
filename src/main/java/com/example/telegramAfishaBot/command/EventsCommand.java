package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.service.CatalogService;
import com.example.telegramAfishaBot.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EventsCommand implements BotCommand{

    private final CatalogService catalogService;

    @Override
    public String getCommand() {
        return "/events";
    }

    @Override
    public BotResponse execute(long chatId, String args) {

        try {

            return catalogService.openCatalog(chatId);
        } catch (AfishaApiException exception) {

            return new BotResponse("Не удалось загрузить мероприятия. Попробуй немного позже", true, false);
        }
    }
}

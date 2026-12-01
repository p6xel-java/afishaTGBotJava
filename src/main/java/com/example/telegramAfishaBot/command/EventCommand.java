package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventCommand implements BotCommand{

    private final EventService eventService;

    private final EventFormatter eventFormatter;

    @Override
    public String getCommand() {
        return "/event";
    }

    @Override
    public BotResponse execute(long chatId, String args) {
        if (args == null || args.isBlank()) {
            return new BotResponse("Укажи ID мероприятия.\n\n Пример: /event 15", true, false);
        }

        try {
            Long eventId = Long.parseLong(args.strip());
            EventResponseDto event = eventService.getEventById(eventId);
            return new BotResponse(eventFormatter.formatDetails(event), true, false);
        } catch (IllegalStateException exception) {
            return new BotResponse("Некорректный ID мероприятия.\n\n Пример: /event 15", true, false);
        } catch (AfishaApiException exception) {
            String message = exception.getStatusCode() == 404 ? "Мероприятие не найдено." : "Не удалось загрузить мероприятие. Попробуй немного позже.";
            return new BotResponse(message, true, false);
        }
    }
}

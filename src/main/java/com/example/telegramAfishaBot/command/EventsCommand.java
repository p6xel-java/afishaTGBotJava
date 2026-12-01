package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.exception.AfishaApiException;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EventsCommand implements BotCommand{

    private final EventService eventService;

    private final EventFormatter eventFormatter;

    @Value("${afisha.events.display-limit}")
    private int displayLimit;

    @Override
    public String getCommand() {
        return "/events";
    }

    @Override
    public BotResponse execute(String args) {

        try {
            List<EventResponseDto> events = eventService.getUpcomingEvents();
            if (events.isEmpty()) {
                return new BotResponse("Ближайших мероприятий пока нет", true, false);
            }

            StringBuilder message = new StringBuilder("🎭 Ближайшие мероприятия\n\n");
            int shown = 0;
            for (EventResponseDto event: events) {
                if (shown >= displayLimit) {
                    break;
                }
                String card = eventFormatter.formatShort(event);

                if (message.length() + card.length() > 3800) {
                    break;
                }
                message.append(card).append("\n");
                shown++;

            }
            message.append("Показано мероприятий: %d из %d".formatted(shown, events.size()));

            return new BotResponse(message.toString(), true, false);
        } catch (AfishaApiException exception) {
            return new BotResponse("Не удалось загрузить мероприятия. Попробуй немного позже", true, false);
        }
    }
}

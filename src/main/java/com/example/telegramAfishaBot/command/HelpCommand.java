package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements BotCommand{

    @Override
    public String getCommand() {
        return "/help";
    }

    @Override
    public BotResponse execute(String args) {
        String message = """
                Доступные команды:

                /start - главное меню
                /events - ближайшие мероприятия
                /event ID - информация о мероприятии
                /help - список команд
                /register - информация о регистрации

                Пример: /event 15
                """;
        return new BotResponse(message, true, false);
    }
}

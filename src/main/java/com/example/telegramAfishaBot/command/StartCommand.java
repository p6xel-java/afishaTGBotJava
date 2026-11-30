package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import org.springframework.stereotype.Component;

@Component
public class StartCommand implements BotCommand{

    @Override
    public String getCommand() {
        return "/start";
    }

    @Override
    public BotResponse execute(String args) {
        String message = """
                Привет! Добро пожаловать в Афишу!

                Афиша — твой помощник в поиске интересных мероприятий.

                Здесь ты сможешь находить концерты, выставки,
                покупать билеты и получать напоминания.

                Бот находится в разработке.

                Используй меню или команду /help.
                """;
        return new BotResponse(message, true, true);
    }
}

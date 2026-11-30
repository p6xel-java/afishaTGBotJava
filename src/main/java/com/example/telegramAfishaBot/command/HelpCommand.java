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

                /start — главное меню
                /help — список команд
                /register — информация о регистрации

                Новые возможности будут добавляться
                по мере развития приложения.
                """;
        return new BotResponse(message, true, false);
    }
}

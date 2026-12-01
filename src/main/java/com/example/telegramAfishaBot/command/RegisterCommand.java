package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import org.springframework.stereotype.Component;

@Component
public class RegisterCommand implements BotCommand{
    @Override
    public String getCommand() {
        return "/register";
    }

    @Override
    public BotResponse execute(long chatId, String args) {
        String message = """
                Для покупки билетов потребуется
                аккаунт на сайте Афиша.

                Регистрация и привязка аккаунта
                будут доступны в следующих обновлениях.
                """;
        return new BotResponse(message, true, false);
    }
}

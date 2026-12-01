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
    public BotResponse execute(long chatId, String args) {
        String message = """
                Привет! Добро пожаловать в Афишу!
                
                Афиша — твой помощник в поиске
                интересных мероприятий.
                
                Уже доступно:
                
                🎭 Каталог ближайших мероприятий
                🔍 Поиск мероприятий
                📝 Подробная информация о событиях
                
                Покупка билетов и личный кабинет
                появятся в следующих обновлениях.
                
                Выбери интересующий раздел в меню
                """;
        return new BotResponse(message, true, true);
    }
}

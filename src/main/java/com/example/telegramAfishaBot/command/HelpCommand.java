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
    public BotResponse execute(long chatId, String args) {
        String message = """
                📖 Доступные команды:
                
                   /start — главное меню
                   /events — каталог мероприятий
                   /event ID — информация о мероприятии
                   /search запрос — поиск мероприятий
                   /register — информация о регистрации
                   /help — список команд
                                    
                   Примеры поиска:
                                   
                   /search концерт
                   /search выставка
                                    
                   Для навигации по каталогу
                   используй кнопки под сообщением.
                                      
                """;
        return new BotResponse(message, true, false);
    }
}

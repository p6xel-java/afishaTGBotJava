package com.example.telegramAfishaBot.keyboard;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class KeyboardFactory {

    public static final String MAIN_MENU = "\uD83C\uDFE0 Главное меню";

    public static final String EVENTS = "🎭 Мероприятия";

    public static final String REGISTER = "\uD83D\uDCDD Регистрация";

    public static final String HELP = "❓ Помощь";

    public ReplyKeyboardMarkup createMainKeyboard() {
        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(EVENTS);

        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(REGISTER);
        secondRow.add(HELP);

        KeyboardRow thirdRow = new KeyboardRow();
        thirdRow.add(MAIN_MENU);

        return ReplyKeyboardMarkup.builder().keyboard(List.of(firstRow, secondRow, thirdRow))
                .resizeKeyboard(true)
                .oneTimeKeyboard(false)
                .selective(false)
                .build();
    }
}

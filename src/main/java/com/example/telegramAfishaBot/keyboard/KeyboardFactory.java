package com.example.telegramAfishaBot.keyboard;

import com.example.telegramAfishaBot.dto.CatalogSession;
import com.example.telegramAfishaBot.dto.EventPage;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class KeyboardFactory {

    public static final String MAIN_MENU = "\uD83C\uDFE0 Главное меню";

    public static final String EVENTS = "🎭 Мероприятия";

    public static final String SEARCH = "🔍 Поиск";

    public static final String REGISTER = "\uD83D\uDCDD Регистрация";

    public static final String HELP = "❓ Помощь";

    public ReplyKeyboardMarkup createMainKeyboard() {
        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(EVENTS);
        firstRow.add(SEARCH);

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

    public InlineKeyboardMarkup createCatalogKeyboard(CatalogSession session, EventPage page, int pageSize) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        int offset = page.getPage() * pageSize;
        for (int i = 0; i < page.getEvents().size(); i++) {
            EventResponseDto event = page.getEvents().get(i);
            rows.add(List.of(button((offset + i + 1) + ". " + shortenTitle(event.getTitle()), callback(session.getId(), "event", offset + 1))));

        }

        List<InlineKeyboardButton> navigation = new ArrayList<>();
        if (page.hasPreviuos()) {
            navigation.add(button("◀ Назад", callback(session.getId(), "page", page.getPage() - 1)));
        }

        if (page.hasNext()) {
            navigation.add(button("Далее ▶", callback(session.getId(), "page", page.getPage() + 1)));
        }

        if (!navigation.isEmpty()) {
            rows.add(navigation);
        }
        rows.add(List.of(button(SEARCH, callback(session.getId(), "search", page.getPage()))));

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup createBackKeyboard(UUID sessionId, int page) {

        return InlineKeyboardMarkup.builder().keyboard(List.of(List.of(button("◀ Назад к каталогу", callback(sessionId, "page", page))))).build();
    }

    private InlineKeyboardButton button(String text, String callbackData) {
        return InlineKeyboardButton.builder().text(text).callbackData(callbackData).build();
    }

    private String callback(UUID sessionId, String action, int value) {

        return "c:%s:%s:%d".formatted(sessionId, action, value);
    }

    private String shortenTitle(String title) {

        if (title == null || title.isBlank()) {
            return "Без названия";
        }

        if (title.codePointCount(0, title.length()) <= 40) {
            return title;
        }

        int end = title.offsetByCodePoints(0, 39);

        return title.substring(0, end) + "…";
    }
}

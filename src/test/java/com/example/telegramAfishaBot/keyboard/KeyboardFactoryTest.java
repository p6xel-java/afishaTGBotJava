package com.example.telegramAfishaBot.keyboard;

import com.example.telegramAfishaBot.dto.CatalogSession;
import com.example.telegramAfishaBot.dto.EventPage;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import org.junit.jupiter.api.Test;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KeyboardFactoryTest {

    private final KeyboardFactory keyboardFactory = new KeyboardFactory();

    @Test
    void createsMainKeyboard() {

        ReplyKeyboardMarkup keyboard = keyboardFactory.createMainKeyboard();
        assertEquals(3, keyboard.getKeyboard().size());
        assertEquals(KeyboardFactory.EVENTS, keyboard.getKeyboard().get(0).get(0).getText());
        assertEquals(KeyboardFactory.SEARCH, keyboard.getKeyboard().get(0).get(1).getText());
        assertEquals(KeyboardFactory.REGISTER, keyboard.getKeyboard().get(1).get(0).getText());
        assertEquals(KeyboardFactory.HELP, keyboard.getKeyboard().get(1).get(1).getText());
        assertEquals(KeyboardFactory.MAIN_MENU, keyboard.getKeyboard().get(2).get(0).getText());
    }

    @Test
    void respectsCallbackDataSizeLimit() {

        EventResponseDto event = EventResponseDto.builder().id(Long.MAX_VALUE).title("Мероприятие").build();

        CatalogSession session = new CatalogSession(UUID.randomUUID(), 100L, "", List.of(event), Instant.now().plusSeconds(900));
        EventPage page = new EventPage(List.of(event), 0, 2, 6);
        var keyboard = keyboardFactory.createCatalogKeyboard(session, page, 5);
        keyboard.getKeyboard()
                .stream()
                .flatMap(List::stream)
                .forEach(button -> {
                    int length = button.getCallbackData()
                            .getBytes(StandardCharsets.UTF_8)
                            .length;
                    assertTrue(length >= 1 && length <= 64);});
    }
}
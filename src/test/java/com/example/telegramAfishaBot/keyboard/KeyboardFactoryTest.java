package com.example.telegramAfishaBot.keyboard;

import org.junit.jupiter.api.Test;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

import static org.junit.jupiter.api.Assertions.*;

class KeyboardFactoryTest {

    private final KeyboardFactory keyboardFactory = new KeyboardFactory();

    @Test
    void createsMainKeyboard() {

        ReplyKeyboardMarkup keyboard = keyboardFactory.createMainKeyboard();
        assertNotNull(keyboard);
        assertEquals(2, keyboard.getKeyboard().size());
        assertEquals(1, keyboard.getKeyboard().get(0).size());
        assertEquals(2, keyboard.getKeyboard().get(1).size());
        assertEquals(KeyboardFactory.MAIN_MENU, keyboard.getKeyboard().get(0).get(0).getText());
        assertEquals(KeyboardFactory.REGISTER, keyboard.getKeyboard().get(1).get(0).getText());
        assertEquals(KeyboardFactory.HELP, keyboard.getKeyboard().get(1).get(1).getText());
    }
}
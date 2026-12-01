package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartCommandTest {

    private final StartCommand command =
            new StartCommand();

    @Test
    void returnsCorrectCommandName() {
        assertEquals("/start", command.getCommand());
    }

    @Test
    void returnsWelcomeMessage() {

        BotResponse response = command.execute(23, "");

        assertAll(
                () -> assertNotNull(response),
                () -> assertTrue(response.getText().contains("Добро пожаловать")),
                () -> assertTrue(response.isShowKeyboard()),
                () -> assertTrue(response.isShowPhoto()));
    }
}
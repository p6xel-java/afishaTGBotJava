package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandDispatcherTest {

    private static final String BOT_USERNAME = "AfishaTelegramBot";

    private CommandDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        dispatcher = new CommandDispatcher(List.of(new StartCommand(), new HelpCommand(), new RegisterCommand()));
    }

    @Test
    void dispatchesStartCommand() {

        BotResponse response = dispatcher.dispatch("/start", BOT_USERNAME).orElseThrow();
        assertTrue(response.isShowKeyboard());
        assertTrue(response.isShowPhoto());
        assertTrue(response.getText().contains("Афишу"));
    }

    @Test
    void dispatchesHelpCommand() {

        BotResponse response = dispatcher.dispatch("/help", BOT_USERNAME).orElseThrow();

        assertTrue(response.isShowKeyboard());
        assertFalse(response.isShowPhoto());
        assertTrue(response.getText().contains("/register"));
    }

    @Test
    void dispatchesRegisterCommand() {

        BotResponse response = dispatcher.dispatch("/register", BOT_USERNAME).orElseThrow();

        assertTrue(response.getText().contains("Регистрация"));

        assertFalse(response.isShowPhoto());
    }

    @Test
    void handlesMainMenuButton() {

        BotResponse response = dispatcher.dispatch(KeyboardFactory.MAIN_MENU, BOT_USERNAME).orElseThrow();

        assertTrue(response.isShowPhoto());
        assertTrue(response.isShowKeyboard());
    }

    @Test
    void handlesHelpButton() {

        BotResponse response = dispatcher.dispatch(KeyboardFactory.HELP, BOT_USERNAME).orElseThrow();

        assertTrue(response.getText().contains("Доступные команды"));
    }

    @Test
    void handlesRegisterButton() {

        BotResponse response = dispatcher.dispatch(KeyboardFactory.REGISTER, BOT_USERNAME).orElseThrow();

        assertTrue(response.getText().contains("Регистрация"));
    }

    @Test
    void handlesUnknownCommand() {

        BotResponse response = dispatcher.dispatch("/unknown", BOT_USERNAME).orElseThrow();

        assertEquals("Неизвестная команда. Попробуйте /help", response.getText());

        assertFalse(response.isShowPhoto());
    }

    @Test
    void ignoresBlankMessage() {

        Optional<BotResponse> response = dispatcher.dispatch("   ", BOT_USERNAME);
        assertTrue(response.isEmpty());
    }

    @Test
    void ignoresNullMessage() {

        assertTrue(dispatcher.dispatch(null, BOT_USERNAME).isEmpty());
    }

    @Test
    void acceptsCommandWithBotMention() {

        assertTrue(dispatcher.dispatch("/start@AfishaTelegramBot", BOT_USERNAME).isPresent());
    }

    @Test
    void ignoresCommandsForAnotherBot() {
        assertTrue(dispatcher.dispatch("/start@AnotherBot", BOT_USERNAME).isEmpty());
    }

    @Test
    void handlesUppercaseCommand() {
        assertTrue(dispatcher.dispatch("/START", BOT_USERNAME).orElseThrow().isShowPhoto());
    }

    @Test
    void handlesExtraWhitespace() {

        assertTrue(dispatcher.dispatch("   /start   ", BOT_USERNAME).orElseThrow().isShowPhoto());
    }

    @Test
    void passesArgumentsToCommand() {

        BotCommand echoCommand = new BotCommand() {
            @Override
            public String getCommand() {
                return "/echo";
            }

            @Override
            public BotResponse execute(String arguments) {
                return new BotResponse(arguments, false, false);
            }};

        CommandDispatcher dispatcher = new CommandDispatcher(List.of(echoCommand));

        BotResponse response = dispatcher.dispatch("/echo Hello world", BOT_USERNAME).orElseThrow();

        assertEquals("Hello world", response.getText());
    }

    @Test
    void rejectsDuplicateCommands() {

        assertThrows(IllegalStateException.class, () -> new CommandDispatcher(List.of(new StartCommand(), new StartCommand())));
    }

    @Test
    void handlesEventsButton() {

        BotCommand eventsCommand = mock(BotCommand.class);
        when(eventsCommand.getCommand()).thenReturn("/events");
        when(eventsCommand.execute("")).thenReturn(new BotResponse("Ближайшие мероприятия", true, false));
        CommandDispatcher dispatcher = new CommandDispatcher(List.of(eventsCommand));
        BotResponse response = dispatcher.dispatch(KeyboardFactory.EVENTS, BOT_USERNAME).orElseThrow();
        assertEquals("Ближайшие мероприятия", response.getText());
        verify(eventsCommand).execute("");
    }
}
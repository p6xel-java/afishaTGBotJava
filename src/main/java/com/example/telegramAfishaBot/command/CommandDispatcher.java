package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CommandDispatcher {

    private final Map<String, BotCommand> commands;

    public CommandDispatcher(List<BotCommand> botCommands) {

        Map<String, BotCommand> registeredCommands = new HashMap<>();

        for (BotCommand command : botCommands) {
            String name = command.getCommand().toLowerCase(Locale.ROOT);

            BotCommand previous = registeredCommands.putIfAbsent(name, command);

            if (previous != null) {
                throw new IllegalStateException("Duplicate bot command '%s': %s and %s".formatted(name, previous.getClass().getSimpleName(), command.getClass().getSimpleName()));
            }
        }

        this.commands = Map.copyOf(registeredCommands);
    }

    public Optional<BotResponse> dispatch(long chatId, String text, String botUsername) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        String normalizedText = normalizeKeyboardButton(text.strip());
        String[] parts = normalizedText.split("\\s+", 2);
        String commandName = parts[0].toLowerCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1].strip() : "";

        int mentionIndex = commandName.indexOf("@");
        if (mentionIndex >= 0) {
            String mentionedBot = commandName.substring(mentionIndex + 1);

            if (!mentionedBot.equalsIgnoreCase(botUsername)) {
                return Optional.empty();
            }

            commandName = commandName.substring(0, mentionIndex);
        }

        BotCommand command = commands.get(commandName);
        if (command == null) {
            return Optional.of(new BotResponse("Неизвестная команда. Попробуйте /help", true, false));
        }

        return Optional.of(command.execute(chatId, args));


    }


    private String normalizeKeyboardButton(String text) {

        switch (text) {
            case KeyboardFactory.MAIN_MENU:
                return "/start";
            case KeyboardFactory.EVENTS:
                return "/events";
            case KeyboardFactory.SEARCH:
                return "/search";
            case KeyboardFactory.REGISTER:
                return "/register";
            case KeyboardFactory.HELP:
                return "/help";
            default:
                return text;
        }
    }


}

package com.example.telegramAfishaBot;

import com.example.telegramAfishaBot.command.CommandDispatcher;
import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Component
public class AfishaTelegramBot extends TelegramLongPollingBot {

    private final String botUsername;

    private final CommandDispatcher commandDispatcher;

    private final KeyboardFactory keyboardFactory;

    public AfishaTelegramBot(@Value("${telegram.bot.token}") String botToken, @Value("${telegram.bot.username}") String botUsername, CommandDispatcher commandDispatcher, KeyboardFactory keyboardFactory) {
        super(botToken);
        this.botUsername = botUsername;
        this.commandDispatcher = commandDispatcher;
        this.keyboardFactory = keyboardFactory;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update == null || !update.hasMessage()) {
            return;
        }

        Message message = update.getMessage();
        if (!message.hasText()) {
            return;
        }

        if (!message.isUserMessage()) {
            return;
        }

        Long chatId = message.getChatId();

        try {
            commandDispatcher.dispatch(message.getText(), botUsername).ifPresent(response -> sendResponse(chatId, response));

        } catch (RuntimeException exception) {

            log.error("Failed to process Telegram update. " + "Update ID: {}, error type: {}", update.getUpdateId(), exception.getClass().getSimpleName());

            sendText(chatId, "Произошла ошибка. Попробуйте чуть позже.", false);
        }
    }

    private void sendResponse(Long chatId, BotResponse response) {

        if (response.isShowPhoto()) {
            sendPhoto(chatId);
        }

        sendText(chatId, response.getText(), response.isShowKeyboard());
    }

    private void sendText(Long chatId, String text, boolean showKeyboard) {

        SendMessage message = SendMessage.builder().chatId(chatId.toString()).text(text).build();

        if (showKeyboard) {
            message.setReplyMarkup(keyboardFactory.createMainKeyboard());
        }

        try {

            execute(message);

        } catch (TelegramApiException exception) {

            log.warn("Failed to send Telegram message. Error type: {}", exception.getClass().getSimpleName());
        }
    }

    private void sendPhoto(Long chatId) {

        ClassPathResource resource = new ClassPathResource("static/afisha.png");

        try (InputStream inputStream = resource.getInputStream()) {
            SendPhoto photo = SendPhoto.builder().chatId(chatId.toString()).photo(new InputFile(inputStream, "afisha.png")).build();
            execute(photo);

        } catch (IOException | TelegramApiException exception) {

            log.warn("Failed to send welcome image. Error type: {}", exception.getClass().getSimpleName());
        }
    }
}
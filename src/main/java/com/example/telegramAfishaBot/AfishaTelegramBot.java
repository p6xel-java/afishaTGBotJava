package com.example.telegramAfishaBot;

import com.example.telegramAfishaBot.callback.CallbackDispatcher;
import com.example.telegramAfishaBot.command.CommandDispatcher;
import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class AfishaTelegramBot extends TelegramLongPollingBot {

    private final String botUsername;

    private final CommandDispatcher commandDispatcher;

    private final CallbackDispatcher callbackDispatcher;

    private final KeyboardFactory keyboardFactory;

    public AfishaTelegramBot(@Value("${telegram.bot.token}") String botToken, @Value("${telegram.bot.username}") String botUsername, CommandDispatcher commandDispatcher, CallbackDispatcher callbackDispatcher, KeyboardFactory keyboardFactory) {
        super(botToken);
        this.botUsername = botUsername;
        this.commandDispatcher = commandDispatcher;
        this.callbackDispatcher = callbackDispatcher;
        this.keyboardFactory = keyboardFactory;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update == null) {
            return;
        }

        if (update.hasCallbackQuery()) {
            handleCallback(update.getCallbackQuery());
            return;
        }

        if (update.hasMessage()) {
            handleMessage(update.getMessage());
        }

    }


    private void handleMessage(Message message) {
        if (!message.hasText() || !message.isUserMessage()) {
            return;
        }

        Long chatId = message.getChatId();
        try {
            commandDispatcher.dispatch(chatId, message.getText(), botUsername).ifPresent(response -> sendResponse(chatId, response));

        } catch (RuntimeException exception) {
            log.error("Failed to process Telegram message. " + "Error type: {}", exception.getClass().getSimpleName());
            sendResponse(chatId, new BotResponse("Произошла ошибка. Попробуй чуть позже.", false, false));
        }
    }

    private void handleCallback(CallbackQuery callbackQuery) {

        answerCallback(callbackQuery.getId());

        if (!(callbackQuery.getMessage() instanceof Message message)) {
            return;
        }

        if (!message.isUserMessage()) {
            return;
        }

        Long chatId = message.getChatId();

        if (callbackQuery.getFrom() == null || !chatId.equals(callbackQuery.getFrom().getId())) {
            return;
        }

        try {

            Optional<BotResponse> response = callbackDispatcher.dispatch(chatId, callbackQuery.getData());

            response.ifPresent(botResponse -> editResponse(message, botResponse));

        } catch (RuntimeException exception) {

            log.error("Failed to process callback. Error type: {}", exception.getClass().getSimpleName());

            sendResponse(chatId, new BotResponse("Не удалось выполнить действие. Попробуй ещё раз.", false, false));
        }
    }

    private void answerCallback(String callbackId) {

        try {

            AnswerCallbackQuery answer = AnswerCallbackQuery.builder().callbackQueryId(callbackId).build();
            execute(answer);

        } catch (TelegramApiException exception) {
            log.warn("Failed to answer callback. Error type: {}", exception.getClass().getSimpleName());
        }
    }

    private void editResponse(Message original, BotResponse response) {

        InlineKeyboardMarkup keyboard = response.getInlineKeyboard() != null ? response.getInlineKeyboard() : InlineKeyboardMarkup.builder().keyboard(List.of()).build();

        EditMessageText message = EditMessageText.builder()
                .chatId(original.getChatId().toString())
                .messageId(original.getMessageId())
                .text(response.getText())
                .replyMarkup(keyboard)
                .build();

        try {

            execute(message);

        } catch (TelegramApiException exception) {

            log.warn("Failed to edit Telegram message. Error type: {}", exception.getClass().getSimpleName());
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
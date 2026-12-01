package com.example.telegramAfishaBot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Getter
@Setter
@AllArgsConstructor
public class BotResponse {

    private String text;

    private boolean showKeyboard;

    private boolean showPhoto;

    private InlineKeyboardMarkup inlineKeyboard;


    public BotResponse(String text, boolean showKeyboard, boolean showPhoto) {
        this(text, showKeyboard, showPhoto, null);
    }

    public BotResponse(String text, InlineKeyboardMarkup inlineKeyboard) {
        this(text, false, false, inlineKeyboard);
    }
}

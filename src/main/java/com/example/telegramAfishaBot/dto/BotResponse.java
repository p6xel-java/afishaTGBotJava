package com.example.telegramAfishaBot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BotResponse {

    private String text;

    private boolean showKeyboard;

    private boolean showPhoto;
}

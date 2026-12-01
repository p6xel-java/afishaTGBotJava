package com.example.telegramAfishaBot.command;

import com.example.telegramAfishaBot.dto.BotResponse;

public interface BotCommand {

    String getCommand();

    BotResponse execute(long chatId, String args);
}

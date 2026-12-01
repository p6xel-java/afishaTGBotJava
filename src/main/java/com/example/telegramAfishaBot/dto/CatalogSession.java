package com.example.telegramAfishaBot.dto;

import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
public class CatalogSession {

    UUID id;

    long chatId;

    String query;

    List<EventResponseDto> events;

    Instant expiresAt;
}

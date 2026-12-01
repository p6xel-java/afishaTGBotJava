package com.example.telegramAfishaBot.model;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.Instant;

@Getter
@Builder
@RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class TelegramSession {

    @ToString.Include
    private final long telegramUserId;

    private final String encryptedAccessToken;

    private final String encryptedRefreshToken;

    @ToString.Include
    private final Instant createdAt;

    @ToString.Include
    private final Instant updatedAt;
}

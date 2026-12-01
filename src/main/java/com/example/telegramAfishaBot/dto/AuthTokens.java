package com.example.telegramAfishaBot.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class AuthTokens {

    private final String  accessToken;

    private final String refreshToken;
}

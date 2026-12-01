package com.example.telegramAfishaBot.exception;

import lombok.Getter;

@Getter
public class AfishaApiException extends RuntimeException{

    private final int statusCode;

    public AfishaApiException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public AfishaApiException(String message, int statusCode) {
        this(message, statusCode, null);
    }
}

package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.dto.AuthTokens;
import com.example.telegramAfishaBot.repository.SessionRepository;
import com.example.telegramAfishaBot.security.TokenEncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    private final TokenEncryptionService encryptionService;

    public void saveSession(long telegramUserId, AuthTokens tokens) {
        validateTelegramUserId(telegramUserId);

        if (tokens == null || tokens.getAccessToken() == null || tokens.getAccessToken().isBlank() || tokens.getRefreshToken() == null || tokens.getRefreshToken().isBlank()) {
            throw new IllegalArgumentException("Необходимы токены доступа и обновления");
        }

        String encryptedAccessToken = encryptionService.encrypt(tokens.getAccessToken(), accessContext(telegramUserId));
        String encryptedRefreshToken = encryptionService.encrypt(tokens.getRefreshToken(), refreshContext(telegramUserId));
        sessionRepository.save(telegramUserId, encryptedAccessToken, encryptedRefreshToken);
    }

    public Optional<AuthTokens> getTokens(long telegramUserId) {

        validateTelegramUserId(telegramUserId);

        return sessionRepository
                .findByTelegramUserId(telegramUserId)
                .map(session -> new AuthTokens(
                        encryptionService.decrypt(session.getEncryptedAccessToken(), accessContext(telegramUserId)),
                        encryptionService.decrypt(session.getEncryptedRefreshToken(), refreshContext(telegramUserId))));
    }

    public boolean hasSession(long telegramUserId) {
        validateTelegramUserId(telegramUserId);
        return sessionRepository.existsByTelegramUserId(telegramUserId);
    }

    public boolean deleteSession(long telegramUserId) {
        validateTelegramUserId(telegramUserId);
        return sessionRepository.deleteByTelegramUserId(telegramUserId);
    }

    private void validateTelegramUserId(long telegramUserId) {
        if (telegramUserId <= 0) {
            throw new IllegalArgumentException("ID пользователя Telegram должен быть положительным числом");
        }
    }

    private String accessContext(long telegramUserId) {
        return "session:" + telegramUserId + ":access";
    }

    private String refreshContext(long telegramUserId) {
        return "session:" + telegramUserId + ":refresh";
    }

}

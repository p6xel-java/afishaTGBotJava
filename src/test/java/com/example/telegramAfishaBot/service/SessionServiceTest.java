package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.dto.AuthTokens;
import com.example.telegramAfishaBot.model.TelegramSession;
import com.example.telegramAfishaBot.repository.SessionRepository;
import com.example.telegramAfishaBot.security.TokenEncryptionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    private static final long USER_ID = 100L;

    private static final String ACCESS_CONTEXT = "session:100:access";

    private static final String REFRESH_CONTEXT = "session:100:refresh";

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private TokenEncryptionService encryptionService;

    @InjectMocks
    private SessionService sessionService;

    @Test
    void savesEncryptedTokens() {

        AuthTokens tokens = new AuthTokens("access-token", "refresh-token");
        when(encryptionService.encrypt("access-token", ACCESS_CONTEXT)).thenReturn("encrypted-access");
        when(encryptionService.encrypt("refresh-token", REFRESH_CONTEXT)).thenReturn("encrypted-refresh");
        sessionService.saveSession(USER_ID, tokens);
        verify(sessionRepository).save(USER_ID, "encrypted-access", "encrypted-refresh");
    }

    @Test
    void returnsDecryptedTokens() {

        TelegramSession session = TelegramSession.builder().telegramUserId(USER_ID).encryptedAccessToken("encrypted-access").encryptedRefreshToken("encrypted-refresh").build();
        when(sessionRepository.findByTelegramUserId(USER_ID)).thenReturn(Optional.of(session));
        when(encryptionService.decrypt("encrypted-access", ACCESS_CONTEXT)).thenReturn("access-token");
        when(encryptionService.decrypt("encrypted-refresh", REFRESH_CONTEXT)).thenReturn("refresh-token");
        AuthTokens tokens = sessionService.getTokens(USER_ID).orElseThrow();
        assertEquals("access-token", tokens.getAccessToken());
        assertEquals("refresh-token", tokens.getRefreshToken());
    }

    @Test
    void returnsEmptyWhenSessionDoesNotExist() {

        when(sessionRepository.findByTelegramUserId(USER_ID)).thenReturn(Optional.empty());
        assertTrue(sessionService.getTokens(USER_ID).isEmpty());
        verifyNoInteractions(encryptionService);
    }

    @Test
    void checksExistingSession() {

        when(sessionRepository.existsByTelegramUserId(USER_ID)).thenReturn(true);
        assertTrue(sessionService.hasSession(USER_ID));
    }

    @Test
    void checksMissingSession() {

        when(sessionRepository.existsByTelegramUserId(USER_ID)).thenReturn(false);
        assertFalse(sessionService.hasSession(USER_ID));
    }

    @Test
    void deletesSession() {

        when(sessionRepository.deleteByTelegramUserId(USER_ID)).thenReturn(true);
        assertTrue(sessionService.deleteSession(USER_ID));
        verify(sessionRepository).deleteByTelegramUserId(USER_ID);
    }

    @Test
    void rejectsInvalidTelegramUserId() {

        assertThrows(IllegalArgumentException.class, () -> sessionService.getTokens(-1L));
        assertThrows(IllegalArgumentException.class, () -> sessionService.hasSession(0L));
        verifyNoInteractions(sessionRepository, encryptionService);
    }

    @Test
    void rejectsEmptyTokens() {

        AuthTokens tokens = new AuthTokens("", "");
        assertThrows(IllegalArgumentException.class, () -> sessionService.saveSession(USER_ID, tokens));
        verifyNoInteractions(sessionRepository, encryptionService);
    }

    @Test
    void doesNotExposeTokensInToString() {

        AuthTokens tokens = new AuthTokens("secret-access-token", "secret-refresh-token");
        assertFalse(tokens.toString().contains("secret-access-token"));
        assertFalse(tokens.toString().contains("secret-refresh-token"));
    }
}
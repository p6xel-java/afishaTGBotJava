package com.example.telegramAfishaBot.repository;

import com.example.telegramAfishaBot.model.TelegramSession;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionRepositoryTest {

    private static final long USER_ID = 100L;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private SessionRepository repository;

    @Test
    void savesSession() {

        repository.save(USER_ID, "encrypted-access", "encrypted-refresh");
        verify(jdbcTemplate).update(anyString(), eq(USER_ID), eq("encrypted-access"), eq("encrypted-refresh"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void findsSessionByTelegramUserId() {

        TelegramSession expected = TelegramSession.builder().telegramUserId(USER_ID).encryptedAccessToken("encrypted-access").encryptedRefreshToken("encrypted-refresh").build();
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(USER_ID))).thenReturn(List.of(expected));
        TelegramSession actual = repository.findByTelegramUserId(USER_ID).orElseThrow();
        assertSame(expected, actual);
    }

    @Test
    @SuppressWarnings("unchecked")
    void returnsEmptyForUnknownUser() {

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(USER_ID))).thenReturn(List.of());
        assertTrue(repository.findByTelegramUserId(USER_ID).isEmpty());
    }

    @Test
    void checksExistingSession() {

        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class), eq(USER_ID))).thenReturn(true);
        assertTrue(repository.existsByTelegramUserId(USER_ID));
    }

    @Test
    void checksMissingSession() {

        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class), eq(USER_ID))).thenReturn(false);
        assertFalse(repository.existsByTelegramUserId(USER_ID));
    }

    @Test
    void deletesSession() {

        when(jdbcTemplate.update(anyString(), eq(USER_ID))).thenReturn(1);
        assertTrue(repository.deleteByTelegramUserId(USER_ID));
    }

    @Test
    void returnsFalseWhenDeletingUnknownSession() {

        when(jdbcTemplate.update(anyString(), eq(USER_ID))).thenReturn(0);
        assertFalse(repository.deleteByTelegramUserId(USER_ID));
    }
}
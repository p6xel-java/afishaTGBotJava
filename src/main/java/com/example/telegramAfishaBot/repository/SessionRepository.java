package com.example.telegramAfishaBot.repository;

import com.example.telegramAfishaBot.model.TelegramSession;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<TelegramSession> ROW_MAPPER = (resultSet, rowNum) -> TelegramSession.builder()
            .telegramUserId(resultSet.getLong("telegram_user_id"))
            .encryptedAccessToken(resultSet.getString("encrypted_access_token"))
            .encryptedRefreshToken(resultSet.getString("encrypted_refresh_token"))
            .createdAt(resultSet.getObject("created_at", OffsetDateTime.class).toInstant())
            .updatedAt(resultSet.getObject("updated_at", OffsetDateTime.class).toInstant())
            .build();


    public void save(long telegramUserId, String encryptedAccessToken, String encryptedRefreshToken) {
        String sql = """
                INSERT INTO telegram_sessions (
                    telegram_user_id,
                    encrypted_access_token,
                    encrypted_refresh_token
                )
                VALUES (?, ?, ?)

                ON CONFLICT (telegram_user_id)
                DO UPDATE SET
                    encrypted_access_token =
                        EXCLUDED.encrypted_access_token,

                    encrypted_refresh_token =
                        EXCLUDED.encrypted_refresh_token,

                    updated_at = NOW()
                """;
        jdbcTemplate.update(sql, telegramUserId, encryptedAccessToken, encryptedRefreshToken);
    }


    public Optional<TelegramSession> findByTelegramUserId(long telegramUserId) {
        String sql = """
                SELECT
                    telegram_user_id,
                    encrypted_access_token,
                    encrypted_refresh_token,
                    created_at,
                    updated_at
                FROM telegram_sessions
                WHERE telegram_user_id = ?
                """;

        List<TelegramSession> sessions = jdbcTemplate.query(sql, ROW_MAPPER, telegramUserId);
        return sessions.stream().findFirst();
    }

    public boolean existsByTelegramUserId(long telegramUserId) {

        String sql = "SELECT EXISTS (SELECT 1 FROM telegram_sessions WHERE telegram_user_id = ?)";

        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, telegramUserId);
        return Boolean.TRUE.equals(exists);
    }

    public boolean deleteByTelegramUserId(long telegramUserId) {

        String sql = "DELETE FROM telegram_sessions WHERE telegram_user_id = ?";

        int deletedRows = jdbcTemplate.update(sql, telegramUserId);
        return deletedRows > 0;
    }
}

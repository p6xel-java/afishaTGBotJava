package com.example.telegramAfishaBot.repository;

import com.example.telegramAfishaBot.dto.CatalogSession;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Repository
public class CatalogSessionRepository {

    private final Map<UUID, CatalogSession> sessions = new LinkedHashMap<>();

    private final Duration sessionTtl;

    private final int maxSessions;

    public CatalogSessionRepository(@Value("${afisha.catalog.session-ttl}") Duration sessionTtl, @Value("${afisha.catalog.max-sessions}") int maxSessions) {
        if (sessionTtl.isNegative() || sessionTtl.isZero() || maxSessions<= 0) {
            throw new IllegalArgumentException("Invalid catalog session configuration");
        }
        this.sessionTtl = sessionTtl;
        this.maxSessions = maxSessions;
    }


    public CatalogSession create(long chatId, String query, List<EventResponseDto> events) {
        Instant now = Instant.now();
        removeExpired(now);
        while (sessions.size() >= maxSessions) {
            UUID oldestId = sessions.keySet().iterator().next();
            sessions.remove(oldestId);
        }

        CatalogSession session = new CatalogSession(UUID.randomUUID(), chatId, query, List.copyOf(events), now.plus(sessionTtl));
        sessions.put(session.getId(), session);
        return session;
    }

    public Optional<CatalogSession> find(UUID sessionId, long chatId) {
        removeExpired(Instant.now());
        CatalogSession session = sessions.get(sessionId);
        if (session == null || session.getChatId() != chatId) {
            return Optional.empty();
        }
        return Optional.of(session);
    }

    private void removeExpired(Instant now) {
        sessions.values().removeIf(session -> !session.getExpiresAt().isAfter(now));
    }
}

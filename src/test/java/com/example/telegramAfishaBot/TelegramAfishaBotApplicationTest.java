package com.example.telegramAfishaBot;

import com.example.telegramAfishaBot.service.SessionService;
import com.example.telegramAfishaBot.repository.SessionRepository;
import com.example.telegramAfishaBot.security.TokenEncryptionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.telegram.telegrambots.meta.generics.BotSession;

import javax.sql.DataSource;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "telegram.bot.enabled=false",
        "telegram.bot.token=123456:test-token",
        "telegram.bot.username=TestAfishaBot",
        "spring.sql.init.mode=never"})
class TelegramAfishaBotApplicationTests {

    @MockitoBean
    private DataSource dataSource;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TokenEncryptionService encryptionService;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("bot.security.encryption-key", () -> Base64.getEncoder().encodeToString(new byte[32]));
    }

    @Test
    void contextLoads() {
    }

    @Test
    void doesNotStartTelegramSessionDuringTests() {

        assertTrue(applicationContext.getBeansOfType(BotSession.class).isEmpty());
    }

    @Test
    void createsSessionComponents() {

        assertAll(
                () -> assertNotNull(sessionService),
                () -> assertNotNull(sessionRepository),
                () -> assertNotNull(encryptionService));
    }
}
package com.example.telegramAfishaBot.security;

import com.example.telegramAfishaBot.exception.TokenEncryptionException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class TokenEncryptionServiceTest {

    private static final String KEY = Base64.getEncoder().encodeToString(new byte[32]);

    private static final String TOKEN = "test-access-token";

    private static final String CONTEXT = "session:100:access";

    private TokenEncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        encryptionService = new TokenEncryptionService(KEY);
    }

    @Test
    void encryptsToken() {

        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        assertNotNull(encrypted);
        assertNotEquals(TOKEN, encrypted);
        assertTrue(encrypted.startsWith("v1:"));
    }

    @Test
    void decryptsToken() {

        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        String decrypted = encryptionService.decrypt(encrypted, CONTEXT);
        assertEquals(TOKEN, decrypted);
    }

    @Test
    void producesDifferentCiphertextForSameToken() {

        String first = encryptionService.encrypt(TOKEN, CONTEXT);
        String second = encryptionService.encrypt(TOKEN, CONTEXT);
        assertNotEquals(first, second);
        assertEquals(TOKEN, encryptionService.decrypt(first, CONTEXT));
        assertEquals(TOKEN, encryptionService.decrypt(second, CONTEXT));
    }

    @Test
    void rejectsInvalidEncryptionKey() {

        assertThrows(TokenEncryptionException.class, () -> new TokenEncryptionService("invalid-key"));
    }

    @Test
    void rejectsIncorrectKeyLength() {

        String shortKey = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(TokenEncryptionException.class, () -> new TokenEncryptionService(shortKey));
    }

    @Test
    void rejectsWrongDecryptionKey() {

        byte[] anotherKey = new byte[32];
        Arrays.fill(anotherKey, (byte) 1);
        TokenEncryptionService anotherService = new TokenEncryptionService(Base64.getEncoder().encodeToString(anotherKey));
        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        assertThrows(TokenEncryptionException.class, () -> anotherService.decrypt(encrypted, CONTEXT));
    }

    @Test
    void detectsTamperedCiphertext() {

        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        byte[] decoded = Base64.getDecoder().decode(encrypted.substring(3));
        decoded[decoded.length - 1] ^= 1;
        String modified = "v1:" + Base64.getEncoder().encodeToString(decoded);
        assertThrows(TokenEncryptionException.class, () -> encryptionService.decrypt(modified, CONTEXT));
    }

    @Test
    void rejectsAnotherUserContext() {

        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        assertThrows(TokenEncryptionException.class, () -> encryptionService.decrypt(encrypted, "session:200:access"));
    }

    @Test
    void rejectsAnotherTokenType() {

        String encrypted = encryptionService.encrypt(TOKEN, CONTEXT);
        assertThrows(TokenEncryptionException.class, () -> encryptionService.decrypt(encrypted, "session:100:refresh"));
    }

    @Test
    void rejectsEmptyToken() {

        assertThrows(IllegalArgumentException.class, () -> encryptionService.encrypt("", CONTEXT));
    }

    @Test
    void rejectsUnsupportedFormat() {

        assertThrows(TokenEncryptionException.class, () -> encryptionService.decrypt("invalid-format", CONTEXT));
    }
}
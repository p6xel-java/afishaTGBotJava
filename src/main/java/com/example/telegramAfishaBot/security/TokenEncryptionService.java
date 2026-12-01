package com.example.telegramAfishaBot.security;

import com.example.telegramAfishaBot.exception.TokenEncryptionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.security.auth.kerberos.EncryptionKey;
import javax.swing.text.html.parser.TagElement;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class TokenEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int KEY_LENGTH = 32;

    private static final int IV_LENGTH = 12;

    private static final int TAG_LENGTH = 128;

    private static final String VERSION = "v1:";

    private final SecretKey secretKey;

    private final SecureRandom secureRandom = new SecureRandom();

    public TokenEncryptionService(@Value("${bot.security.encryption-key}") String encodedKey) {
        byte[] key;

        try {
            key = Base64.getDecoder().decode(encodedKey);
        } catch (IllegalArgumentException exception) {
            throw new TokenEncryptionException("Ключ шифрования должен быть в формате Base64", exception);
        }

        if (key.length != KEY_LENGTH) {
            throw new TokenEncryptionException("Ключ шифрования должен содержать ровно 32 байтв");
        }
        this.secretKey = new SecretKeySpec(key, "AES");
    }


    public String encrypt(String token, String context) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Токен не должен быть пустым");
        }

        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);
            cipher.updateAAD(context.getBytes(StandardCharsets.UTF_8));

            byte[] encrypted = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));

            byte[] result = ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array();

            return VERSION + Base64.getEncoder().encodeToString(result);

        } catch (GeneralSecurityException exception) {

            throw new TokenEncryptionException("Не удалось зашифровать токен", exception);
        }

    }


    public String decrypt(String encryptedToken, String context) {

        if (encryptedToken == null || !encryptedToken.startsWith(VERSION)) {
            throw new TokenEncryptionException("Неподдерживаемый формат зашифрованного токена");
        }

        try {

            byte[] decoded = Base64.getDecoder().decode(encryptedToken.substring(VERSION.length()));

            if (decoded.length <= IV_LENGTH + TAG_LENGTH / 8) {
                throw new TokenEncryptionException("Недопустимая длина зашифрованного токена");
            }

            ByteBuffer buffer = ByteBuffer.wrap(decoded);
            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);
            cipher.updateAAD(context.getBytes(StandardCharsets.UTF_8));

            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (GeneralSecurityException | IllegalArgumentException exception) {

            throw new TokenEncryptionException("Не удалось расшифровать токен", exception);
        }
    }



}

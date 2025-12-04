package com.example.bankcards.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Конфигурация секретного ключа
 */

@Configuration
public class CryptoConfig {

    @Bean
    public SecretKey panAesKey() {
        String base64 = System.getenv("PAN_AES_KEY_B64");
        if (base64 == null || base64.isBlank()) {
            throw new IllegalStateException("PAN_AES_KEY_B64 not set in environment");
        }
        byte[] keyBytes = Base64.getDecoder().decode(base64);
        return new SecretKeySpec(keyBytes, "AES");
    }
}

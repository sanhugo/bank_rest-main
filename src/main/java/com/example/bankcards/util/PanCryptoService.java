package com.example.bankcards.util;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PanCryptoService {

    private final SecretKey panAesKey;
    private SecureRandom random;

    @PostConstruct
    public void init() {
        this.random = new SecureRandom();
    }

    public String encrypt(String pan) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        byte[] iv = new byte[12];
        random.nextBytes(iv);

        cipher.init(Cipher.ENCRYPT_MODE, panAesKey, new GCMParameterSpec(128, iv));
        byte[] cipherText = cipher.doFinal(pan.getBytes());

        ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherText.length);
        buffer.put(iv);
        buffer.put(cipherText);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

    public String decrypt(String encryptedBase64) throws Exception {
        byte[] encrypted = Base64.getDecoder().decode(encryptedBase64);
        ByteBuffer buffer = ByteBuffer.wrap(encrypted);

        byte[] iv = new byte[12];
        buffer.get(iv);

        byte[] cipherText = new byte[buffer.remaining()];
        buffer.get(cipherText);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, panAesKey, new GCMParameterSpec(128, iv));

        return new String(cipher.doFinal(cipherText));
    }
}

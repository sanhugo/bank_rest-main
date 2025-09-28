package com.example.bankcards.util;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class PanGenerator {

    private static final String BIN = "400000";
    private final SecureRandom random = new SecureRandom();

    public String generate(long seq) {
        // смешиваем seq + random
        long salt = random.nextInt(1_000_000);
        long mixed = (seq * 31 + salt) % 1_000_000_000L;

        String accountNumber = String.format("%09d", mixed);
        String withoutCheck = BIN + accountNumber;

        char checkDigit = luhnCheckDigit(withoutCheck);
        return withoutCheck + checkDigit;
    }

    private char luhnCheckDigit(String number) {
        int sum = 0;
        boolean alternate = true;
        for (int i = number.length() - 1; i >= 0; i--) {
            int n = number.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return (char) ((10 - (sum % 10)) % 10 + '0');
    }
}


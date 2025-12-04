package com.example.bankcards.exception.exceptions;

/**
 * Выбрасывается, если не удалось создать карту
 */
public class CardGenerationException extends RuntimeException{
    public CardGenerationException(Throwable cause) {
        super("Не удалось создать карту", cause);
    }
}

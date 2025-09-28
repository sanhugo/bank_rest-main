package com.example.bankcards.exception.exceptions;

public class CardGenerationException extends RuntimeException{
    public CardGenerationException(Throwable cause) {
        super("Не удалось создать карту", cause);
    }
}

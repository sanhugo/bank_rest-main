package com.example.bankcards.exception.exceptions;

public class AlreadyBlockedCardException extends RuntimeException {
    public AlreadyBlockedCardException() {
        super("Запрос на блокировку отправлен ранее");
    }
}

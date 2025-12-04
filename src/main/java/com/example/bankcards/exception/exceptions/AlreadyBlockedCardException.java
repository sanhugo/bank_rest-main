package com.example.bankcards.exception.exceptions;

/**
 * Исключение при имеющемся запросе на блокировку
 */
public class AlreadyBlockedCardException extends RuntimeException {
    public AlreadyBlockedCardException() {
        super("Запрос на блокировку отправлен ранее");
    }
}

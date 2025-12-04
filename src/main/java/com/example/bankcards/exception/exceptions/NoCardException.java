package com.example.bankcards.exception.exceptions;

/**
 * Исключение: отсутствует карта
 */
public class NoCardException extends RuntimeException {
    public NoCardException()
    {
        super("Карта не найдена");
    }
}

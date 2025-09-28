package com.example.bankcards.exception.exceptions;

public class NoCardException extends RuntimeException {
    public NoCardException()
    {
        super("Карта не найдена");
    }
}

package com.example.bankcards.exception.exceptions;

public class NotActiveCardException extends RuntimeException {
    public NotActiveCardException() {
        super("Недостаточно средств на карте");
    }
}

package com.example.bankcards.exception.exceptions;

/**
 * Блокировка перевода при попытке перевести не на свою карту
 */
public class UserTransactionException extends RuntimeException {
    public UserTransactionException() {
        super("Заблокирован перевод, поскольку не все участвующие в переводе карты принадлежат текущему пользователю");
    }
}

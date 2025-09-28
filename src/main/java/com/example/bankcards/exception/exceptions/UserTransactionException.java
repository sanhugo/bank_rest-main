package com.example.bankcards.exception.exceptions;

public class UserTransactionException extends RuntimeException {
    public UserTransactionException() {
        super("Заблокирован перевод, поскольку не все участвующие в переводе карты принадлежат текущему пользователю");
    }
}

package com.example.bankcards.exception.exceptions;

/**
 * Пользователь уже зарегистрирован
 */
public class UserAlreadyExistsException extends RuntimeException
{
    public UserAlreadyExistsException(String message)
    {
        super(message);
    }
}

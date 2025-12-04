package com.example.bankcards.exception.exceptions;

/**
 * Не найден пользователь
 */
public class UserNotFoundException extends RuntimeException
{
    public UserNotFoundException(String message)
    {
        super(message);
    }
}

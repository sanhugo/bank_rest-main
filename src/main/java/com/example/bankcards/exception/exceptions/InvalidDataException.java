package com.example.bankcards.exception.exceptions;

/**
 * Недействительные данные
 */
public class InvalidDataException extends RuntimeException
{
    public InvalidDataException(String message)
    {
        super(message);
    }
}

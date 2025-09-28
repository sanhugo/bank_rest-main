package com.example.bankcards.exception.exceptions;

public class BalanceException extends RuntimeException
{
    public BalanceException()
    {
        super("Баланс ниже переводимой суммы");
    }
}

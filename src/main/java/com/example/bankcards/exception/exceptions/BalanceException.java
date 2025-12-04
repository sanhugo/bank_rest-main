package com.example.bankcards.exception.exceptions;

/**
 * Ошибка баланса исходящей карты
 */
public class BalanceException extends RuntimeException
{
    public BalanceException()
    {
        super("Баланс ниже переводимой суммы");
    }
}

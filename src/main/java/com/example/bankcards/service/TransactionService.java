package com.example.bankcards.service;

import com.example.bankcards.dto.transaction.MoneyDiffDTO;
import com.example.bankcards.dto.transaction.TransactionDTO;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.exceptions.BalanceException;
import com.example.bankcards.exception.exceptions.NoCardException;
import com.example.bankcards.exception.exceptions.NotActiveCardException;
import com.example.bankcards.exception.exceptions.UserTransactionException;
import com.example.bankcards.repository.TransactionRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class TransactionService {
    private final TransactionRepo transactionRepo;
    private final CardService cardService;
    public TransactionService(TransactionRepo transactionRepo, CardService cardService) {
        this.transactionRepo = transactionRepo;
        this.cardService = cardService;
    }
    public void newTransaction(TransactionDTO newTransaction, String login) {
        if (cardService.findCards(newTransaction)) {
            boolean status = cardService.checkStatusesForTransaction(newTransaction.getOutcomingpan(),newTransaction.getIncomingpan());
            if (status) {
                boolean sameUser = cardService.checkUser(newTransaction.getOutcomingpan(), newTransaction.getIncomingpan(), login);
                if (sameUser) {
                    boolean hasBalance = cardService.checkAbility(newTransaction.getOutcomingpan(), newTransaction.getRubles(), newTransaction.getCents());
                    if (hasBalance) {
                        Transaction t = new Transaction();
                        t.setOutcomingcard(cardService.getCard(newTransaction.getOutcomingpan()));
                        t.setIncomingcard(cardService.getCard(newTransaction.getIncomingpan()));
                        t.setTransactionrubles(newTransaction.getRubles());
                        t.setTansactioncents(newTransaction.getCents());
                        t.setTransactiondate(LocalDate.now());
                        t.setTransactiontime(LocalTime.now());
                        transactionRepo.save(t);
                        MoneyDiffDTO md1 = new MoneyDiffDTO(newTransaction.getOutcomingpan(), newTransaction.getRubles(), newTransaction.getCents());
                        MoneyDiffDTO md2 = new MoneyDiffDTO(newTransaction.getIncomingpan(), newTransaction.getRubles(), newTransaction.getCents());
                        cardService.change(md1, true); //у первой карты отнимаем
                        cardService.change(md2, false); //ко второй прибавляем
                    } else throw new BalanceException();
                }
                else throw new UserTransactionException();
            }
            else throw new NotActiveCardException();
        }
        else throw new NoCardException();
    }
}

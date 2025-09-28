package com.example.bankcards.service;

import com.example.bankcards.dto.transaction.MoneyDiffDTO;
import com.example.bankcards.dto.transaction.TransactionDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardState;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.exceptions.BalanceException;
import com.example.bankcards.exception.exceptions.NoCardException;
import com.example.bankcards.exception.exceptions.NotActiveCardException;
import com.example.bankcards.exception.exceptions.UserTransactionException;
import com.example.bankcards.repository.TransactionRepo;
import com.example.bankcards.util.PanCryptoService;
import com.example.bankcards.util.PanGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private static PanCryptoService panCryptoService;
    private static PanGenerator panGenerator;

    private static String RAW_PAN_1;
    private static String RAW_PAN_2;
    private static String ENCRYPTED_PAN_1;
    private static String ENCRYPTED_PAN_2;

    private TransactionRepo transactionRepo;
    private CardService cardService;
    private TransactionService transactionService;

    @BeforeAll
    static void initAll() throws Exception {
        // Генерация AES ключа
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        SecretKey key = keyGen.generateKey();

        panCryptoService = new PanCryptoService(key);
        panCryptoService.init();

        panGenerator = new PanGenerator();

        // Генерация реальных PAN через PanGenerator
        RAW_PAN_1 = panGenerator.generate(1001L);
        RAW_PAN_2 = panGenerator.generate(1002L);

        // Шифруем PAN
        ENCRYPTED_PAN_1 = panCryptoService.encrypt(RAW_PAN_1);
        ENCRYPTED_PAN_2 = panCryptoService.encrypt(RAW_PAN_2);
    }

    @BeforeEach
    void setUp() {
        transactionRepo = mock(TransactionRepo.class);
        cardService = mock(CardService.class);
        transactionService = new TransactionService(transactionRepo, cardService);
    }

    // ========================================
    // Успешная транзакция
    // ========================================
    @Test
    void newTransaction_success() {
        TransactionDTO dto = new TransactionDTO();
        dto.setOutcomingpan(ENCRYPTED_PAN_1);
        dto.setIncomingpan(ENCRYPTED_PAN_2);
        dto.setRubles(100L);
        dto.setCents(50);

        String login = "user1";

        // Моки CardService
        when(cardService.findCards(dto)).thenReturn(true);
        when(cardService.checkStatusesForTransaction(ENCRYPTED_PAN_1, ENCRYPTED_PAN_2)).thenReturn(true);
        when(cardService.checkUser(ENCRYPTED_PAN_1, ENCRYPTED_PAN_2, login)).thenReturn(true);
        when(cardService.checkAbility(ENCRYPTED_PAN_1, 100L, 50)).thenReturn(true);

        Card outCard = new Card();
        outCard.setEncryptedPan(ENCRYPTED_PAN_1);
        outCard.setState(CardState.ACTIVE);

        Card inCard = new Card();
        inCard.setEncryptedPan(ENCRYPTED_PAN_2);
        inCard.setState(CardState.ACTIVE);

        when(cardService.getCard(ENCRYPTED_PAN_1)).thenReturn(outCard);
        when(cardService.getCard(ENCRYPTED_PAN_2)).thenReturn(inCard);

        // Вызов метода
        transactionService.newTransaction(dto, login);

        // Проверка сохраненной транзакции
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepo).save(captor.capture());
        Transaction savedTransaction = captor.getValue();

        assertEquals(outCard, savedTransaction.getOutcomingcard());
        assertEquals(inCard, savedTransaction.getIncomingcard());
        assertEquals(100L, savedTransaction.getTransactionrubles());
        assertEquals(50, savedTransaction.getTansactioncents());
        assertEquals(savedTransaction.getTransactiondate(), LocalDate.now());

        verify(cardService).change(any(MoneyDiffDTO.class), eq(true));
        verify(cardService).change(any(MoneyDiffDTO.class), eq(false));
    }

    // ========================================
    // Ветки с исключениями
    // ========================================
    @Test
    void newTransaction_noCard_throws() {
        TransactionDTO dto = new TransactionDTO();
        when(cardService.findCards(dto)).thenReturn(false);

        assertThrows(NoCardException.class, () -> transactionService.newTransaction(dto, "user1"));
    }

    @Test
    void newTransaction_notActiveCard_throws() {
        TransactionDTO dto = new TransactionDTO();
        when(cardService.findCards(dto)).thenReturn(true);
        when(cardService.checkStatusesForTransaction(dto.getOutcomingpan(), dto.getIncomingpan())).thenReturn(false);

        assertThrows(NotActiveCardException.class, () -> transactionService.newTransaction(dto, "user1"));
    }

    @Test
    void newTransaction_userMismatch_throws() {
        TransactionDTO dto = new TransactionDTO();
        when(cardService.findCards(dto)).thenReturn(true);
        when(cardService.checkStatusesForTransaction(dto.getOutcomingpan(), dto.getIncomingpan())).thenReturn(true);
        when(cardService.checkUser(dto.getOutcomingpan(), dto.getIncomingpan(), "user1")).thenReturn(false);

        assertThrows(UserTransactionException.class, () -> transactionService.newTransaction(dto, "user1"));
    }

    @Test
    void newTransaction_insufficientBalance_throws() {
        TransactionDTO dto = new TransactionDTO();
        when(cardService.findCards(dto)).thenReturn(true);
        when(cardService.checkStatusesForTransaction(dto.getOutcomingpan(), dto.getIncomingpan())).thenReturn(true);
        when(cardService.checkUser(dto.getOutcomingpan(), dto.getIncomingpan(), "user1")).thenReturn(true);
        when(cardService.checkAbility(dto.getOutcomingpan(), dto.getRubles(), dto.getCents())).thenReturn(false);

        assertThrows(BalanceException.class, () -> transactionService.newTransaction(dto, "user1"));
    }
}


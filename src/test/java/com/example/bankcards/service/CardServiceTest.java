package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardBalanceDTO;
import com.example.bankcards.dto.card.CardPanDTO;
import com.example.bankcards.dto.transaction.MoneyDiffDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardState;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepo;
import com.example.bankcards.repository.PanSequenceDAO;
import com.example.bankcards.util.PanCryptoService;
import com.example.bankcards.util.PanGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardServiceTest {

    private static PanCryptoService panCryptoService;
    private static PanGenerator panGenerator;

    private CardRepo cardRepo;
    private UserService userService;
    private PanSequenceDAO panSequenceDAO;

    private CardService cardService;

    private static String RAW_PAN_1, RAW_PAN_2, RAW_PAN_3, RAW_PAN_4;
    private static String ENCRYPTED_PAN_1, ENCRYPTED_PAN_2, ENCRYPTED_PAN_3, ENCRYPTED_PAN_4;

    @BeforeAll
    static void initAll() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        SecretKey key = keyGen.generateKey();

        panCryptoService = new PanCryptoService(key);
        panCryptoService.init();
        panGenerator = new PanGenerator();

        RAW_PAN_1 = panGenerator.generate(1001L);
        ENCRYPTED_PAN_1 = panCryptoService.encrypt(RAW_PAN_1);

        RAW_PAN_2 = panGenerator.generate(1002L);
        ENCRYPTED_PAN_2 = panCryptoService.encrypt(RAW_PAN_2);

        RAW_PAN_3 = panGenerator.generate(1003L);
        ENCRYPTED_PAN_3 = panCryptoService.encrypt(RAW_PAN_3);

        RAW_PAN_4 = panGenerator.generate(1004L);
        ENCRYPTED_PAN_4 = panCryptoService.encrypt(RAW_PAN_4);
    }

    @BeforeEach
    void init() {
        cardRepo = mock(CardRepo.class);
        userService = mock(UserService.class);
        panSequenceDAO = mock(PanSequenceDAO.class);
        cardService = new CardService(cardRepo, userService, panSequenceDAO, panCryptoService, panGenerator);
    }

    @Test
    void addCard_success() throws Exception {
        when(panSequenceDAO.nextSequence()).thenReturn(1001L);
        User user = new User();
        when(userService.findUser("alex")).thenReturn(user);

        // Мокаем генерацию PAN, чтобы она возвращала фиксированное значение
        String fixedPan = "4000001234567890";
        PanGenerator panGeneratorMock = mock(PanGenerator.class);
        when(panGeneratorMock.generate(1001L)).thenReturn(fixedPan);

        CardService service = new CardService(cardRepo, userService, panSequenceDAO, panCryptoService, panGeneratorMock);

        service.addCard("alex");

        ArgumentCaptor<Card> captor = ArgumentCaptor.forClass(Card.class);
        verify(cardRepo).save(captor.capture());
        Card savedCard = captor.getValue();

        assertEquals(CardState.INACTIVE, savedCard.getState());
        assertFalse(savedCard.getRequestedblock());
        assertEquals(user, savedCard.getOwner());
        assertEquals(0L, savedCard.getRubles());
        assertEquals(0, savedCard.getCents());
        assertEquals(fixedPan.substring(fixedPan.length() - 4), savedCard.getLast4());
        assertNotNull(savedCard.getEncryptedPan());
    }

    @Test
    void checkStatusesForTransaction_activeAndInactive() {
        when(cardRepo.findStateByPan(ENCRYPTED_PAN_1)).thenReturn(CardState.INACTIVE);
        when(cardRepo.findStateByPan(ENCRYPTED_PAN_2)).thenReturn(CardState.ACTIVE);

        assertFalse(cardService.checkStatusesForTransaction(ENCRYPTED_PAN_1, ENCRYPTED_PAN_2));
    }

    @Test
    void checkAbility_enoughBalance() {
        CardBalanceDTO balanceDTO = new CardBalanceDTO(200L, 60);
        when(cardRepo.findBalanceByPan(ENCRYPTED_PAN_1)).thenReturn(balanceDTO);

        assertTrue(cardService.checkAbility(ENCRYPTED_PAN_1, 100L, 50));
    }

    @Test
    void checkAbility_notEnoughBalance() {
        CardBalanceDTO balanceDTO = new CardBalanceDTO(50L, 0);
        when(cardRepo.findBalanceByPan(ENCRYPTED_PAN_1)).thenReturn(balanceDTO);

        assertFalse(cardService.checkAbility(ENCRYPTED_PAN_1, 100L, 0));
    }

    @Test
    void change_decreaseBalance() {
        MoneyDiffDTO md = new MoneyDiffDTO(ENCRYPTED_PAN_1, 100L, 50);
        CardBalanceDTO balanceDTO = new CardBalanceDTO(200L, 60);

        when(cardRepo.findBalanceByPan(ENCRYPTED_PAN_1)).thenReturn(balanceDTO);

        cardService.change(md, true);

        assertEquals(100L, balanceDTO.getRubles());
        assertEquals(10, balanceDTO.getCents());
        verify(cardRepo).updateRublesAndCentsByEncryptedPan(balanceDTO.getRubles(), balanceDTO.getCents(), ENCRYPTED_PAN_1);
    }

    @Test
    void change_increaseBalance_withCentsOverflow() {
        MoneyDiffDTO md = new MoneyDiffDTO(ENCRYPTED_PAN_1, 50L, 80);
        CardBalanceDTO balanceDTO = new CardBalanceDTO(100L, 30);

        when(cardRepo.findBalanceByPan(ENCRYPTED_PAN_1)).thenReturn(balanceDTO);

        cardService.change(md, false);

        assertEquals(151L, balanceDTO.getRubles());
        assertEquals(10, balanceDTO.getCents());
        verify(cardRepo).updateRublesAndCentsByEncryptedPan(balanceDTO.getRubles(), balanceDTO.getCents(), ENCRYPTED_PAN_1);
    }

    @Test
    void blockRequest_success() {
        Card card = new Card();
        card.setState(CardState.ACTIVE);
        card.setRequestedblock(false);

        when(cardRepo.findByEncryptedPan(ENCRYPTED_PAN_1)).thenReturn(card);

        CardPanDTO dto = new CardPanDTO(ENCRYPTED_PAN_1);
        cardService.blockRequest(dto);

        assertTrue(card.getRequestedblock());
        verify(cardRepo).save(card);
    }

    @Test
    void blockRequest_alreadyBlocked() {
        Card card = new Card();
        card.setState(CardState.ACTIVE);
        card.setRequestedblock(true);

        when(cardRepo.findByEncryptedPan(ENCRYPTED_PAN_1)).thenReturn(card);

        CardPanDTO dto = new CardPanDTO(ENCRYPTED_PAN_1);
        assertThrows(com.example.bankcards.exception.exceptions.AlreadyBlockedCardException.class,
                () -> cardService.blockRequest(dto));
    }
}

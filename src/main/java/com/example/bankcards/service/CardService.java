package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardBalanceDTO;
import com.example.bankcards.dto.card.CardPanDTO;
import com.example.bankcards.dto.card.CardVisualAdminDTO;
import com.example.bankcards.dto.card.UserCardDTO;
import com.example.bankcards.dto.transaction.MoneyDiffDTO;
import com.example.bankcards.dto.transaction.TransactionDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardState;
import com.example.bankcards.exception.exceptions.AlreadyBlockedCardException;
import com.example.bankcards.exception.exceptions.CardGenerationException;
import com.example.bankcards.repository.CardRepo;
import com.example.bankcards.repository.PanSequenceDAO;
import com.example.bankcards.util.CardSpecification;
import com.example.bankcards.util.PanCryptoService;
import com.example.bankcards.util.PanGenerator;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CardService {
    private final CardRepo  cardRepo;
    private final UserService userService;
    private final PanSequenceDAO panSeqDao;
    private final PanCryptoService panEncryptor;
    private final PanGenerator panGenerator;


    public CardService(CardRepo cardRepo, UserService userService, PanSequenceDAO panSeqDao, PanCryptoService panEncryptor, PanGenerator panGenerator) {
        this.cardRepo = cardRepo;
        this.userService = userService;
        this.panSeqDao = panSeqDao;
        this.panEncryptor = panEncryptor;
        this.panGenerator = panGenerator;
    }

    public void addCard(String login) {
        try {
            long seq = panSeqDao.nextSequence();
            String pan = panGenerator.generate(seq);

            String encryptedPan = panEncryptor.encrypt(pan);
            String last4 = pan.substring(pan.length() - 4);
            Card card = new Card();
            card.setState(CardState.INACTIVE);
            card.setRequestedblock(false);
            card.setOwner(userService.findUser(login));
            card.setExpiryDate(LocalDate.now().plusYears(5));
            card.setRubles(0L);
            card.setCents(0);
            card.setEncryptedPan(encryptedPan);
            card.setLast4(last4);
            cardRepo.save(card);
        } catch (Exception e)
        {
            throw new CardGenerationException(e);
        }
    }

    public void blockRequest(@Valid CardPanDTO cardDto) {
        Card card = cardRepo.findByEncryptedPan(cardDto.getEncryptedPan());
        if (!card.getRequestedblock() && card.getState()==CardState.ACTIVE)
        {
        card.setRequestedblock(true);
        cardRepo.save(card);
        }
        else throw new AlreadyBlockedCardException();
    }

    public List<CardVisualAdminDTO> getCards() {
        return cardRepo.findAllCards();
    }

    public boolean findCards(TransactionDTO newTransaction) {
        return cardRepo.existsByEncryptedPan(newTransaction.getIncomingpan()) && cardRepo.existsByEncryptedPan(newTransaction.getOutcomingpan());
    }

    public Page<UserCardDTO> getUserCards(String login,
                                          Boolean requestedBlock,
                                          LocalDate expiryDate,
                                          CardState state,
                                          int page,
                                          int size) {

        // Pageable для пагинации
        PageRequest pageable = PageRequest.of(page, size);

        // Specification с обязательным UUID
        Specification<Card> spec = Specification
                .where(CardSpecification.belongsToUser(login))
                .and(CardSpecification.hasRequestedBlock(requestedBlock))
                .and(CardSpecification.hasExpiryDate(expiryDate))
                .and(CardSpecification.hasState(state));

        // Возвращаем Page<UserCardDTO>, маппим прямо в сервисе
        return cardRepo.findAll(spec, pageable)
                .map(c -> new UserCardDTO(
                        c.getEncryptedPan(),
                        "**** **** **** "+c.getLast4(),
                        c.getExpiryDate(),
                        c.getState(),
                        c.getRequestedblock(),
                        c.getRubles(),
                        c.getCents()
                ));
    }

    public boolean checkAbility(@NotBlank String outcomingpan, @PositiveOrZero Long rubles, @PositiveOrZero Integer cents) {
        CardBalanceDTO cb = cardRepo.findBalanceByPan(outcomingpan);
        int res = cb.getRubles().compareTo(rubles);
        if (res<0)
        {
            return false;
        } else if (res == 0) {
            return cb.getCents().compareTo(cents) >= 0;
        }
        else return true;
    }

    public Card getCard(@NotBlank String pan) {
        return cardRepo.findByEncryptedPan(pan);
    }

    public boolean checkStatusesForTransaction(@NotBlank String outcomingpan, @NotBlank String incomingpan) {
        CardState cs = cardRepo.findStateByPan(outcomingpan);
        CardState c = cardRepo.findStateByPan(incomingpan);
        return c.equals(CardState.ACTIVE) && cs.equals(CardState.ACTIVE);
    }

    public void change(MoneyDiffDTO md1, boolean b) {
        CardBalanceDTO d = cardRepo.findBalanceByPan(md1.getEncryptedpan());
        if (b)
        {
            d.setCents(d.getCents()-md1.getCents());
            d.setRubles(d.getRubles()-md1.getRubles());
            if (d.getCents()< 0)
            {
                d.setCents(d.getCents()+100);
                d.setRubles(d.getRubles()-1);
            }
        }
        else
        {
            d.setCents(d.getCents()+md1.getCents());
            d.setRubles(d.getRubles()+md1.getRubles());
            if (d.getCents()> 99)
            {
                d.setCents(d.getCents()-100);
                d.setRubles(d.getRubles()+1);
            }
        }
        cardRepo.updateRublesAndCentsByEncryptedPan(d.getRubles(),d.getCents(),md1.getEncryptedpan());
    }

    public void activateCard(CardPanDTO cardPanDTO) {
        cardRepo.updateStateByEncryptedPan(CardState.ACTIVE,cardPanDTO.getEncryptedPan());
    }

    public boolean checkUser(@NotBlank String outcomingpan, @NotBlank String incomingpan, @NotNull String login) {
        UUID out = cardRepo.getUser(outcomingpan);
        return out.equals(cardRepo.getUser(incomingpan)) && out.equals(userService.getUserId(login));
    }
}

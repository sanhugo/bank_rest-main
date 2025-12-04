package com.example.bankcards.repository;

import com.example.bankcards.dto.card.CardBalanceDTO;
import com.example.bankcards.dto.card.CardVisualAdminDTO;
import com.example.bankcards.dto.card.UserCardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardState;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.*;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * DAO для карт
 */
@Repository
public interface CardRepo extends JpaRepository<Card,Long>, JpaSpecificationExecutor<Card> {
    Card findByEncryptedPan(String encryptedPan);

    @Query("""
    SELECT new com.example.bankcards.dto.card.CardVisualAdminDTO(
        c.encryptedPan,
        CONCAT('**** **** **** ', c.last4),
        u.login,
        u.publicId,
        c.expiryDate,
        c.state,
        c.requestedblock
    )
    FROM Card c
    JOIN c.owner u
    """)
    List<CardVisualAdminDTO> findAllCards();

    List<UserCardDTO> findByOwner_PublicId(UUID publicId);

    boolean existsByEncryptedPan(String encryptedPan);

    @Query("select c.rubles,c.cents from Card c where c.encryptedPan=:outcomingpan")
    CardBalanceDTO findBalanceByPan(@NotBlank String outcomingpan);

    @Query("select c.state from Card c where c.encryptedPan=:uotcomingpan")
    CardState findStateByPan(@NotBlank String outcomingpan);

    @Transactional
    @Modifying
    @Query("update Card c set c.rubles = ?1, c.cents = ?2 where c.encryptedPan = ?3")
    void updateRublesAndCentsByEncryptedPan(@NonNull Long rubles, @NonNull Integer cents, String encryptedPan);

    @Transactional
    @Modifying
    @Query("update Card c set c.state = ?1 where c.encryptedPan = ?2")
    void updateStateByEncryptedPan(@NonNull CardState state, String encryptedPan);
    @Query("select c.owner.id from Card c where c.encryptedPan=:outcomingpan")
    UUID getUser(@NotBlank String outcomingpan);
}

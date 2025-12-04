package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Сущность карты
 */

@Entity
@Table(name = "cards")
@Getter
@Setter
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "encrypted_pan", nullable = false, unique = true, length = 512)
    private String encryptedPan;

    @Column(nullable = false,name="last4")
    private String last4;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardState state;

    @Column(nullable = false)
    private Boolean requestedblock;

    @Column(nullable = false)
    private Long rubles;

    @Column(nullable = false)
    private Integer cents;
}
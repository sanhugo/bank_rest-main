package com.example.bankcards.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Переводы между картами
 */

@Entity
@Getter
@Setter
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;
    @JoinColumn(nullable = false,name = "outcomingcardid")
    @ManyToOne
    private Card outcomingcard;
    @JoinColumn(nullable = false,name = "incomingcardid")
    @ManyToOne
    private Card incomingcard;
    @Column(nullable = false)
    @PositiveOrZero
    private Long transactionrubles;
    @Column(nullable = false)
    @PositiveOrZero
    private Integer tansactioncents;
    @Column(nullable = false)
    private LocalDate transactiondate;
    @Column(nullable = false)
    private LocalTime transactiontime;
}

package com.example.bankcards.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO для изменения баланса карты вследствие успешно проведенного перевода
 */

@Getter
@Setter
@AllArgsConstructor
public class MoneyDiffDTO {
    @NotBlank
    private String encryptedpan;
    @NotNull
    @PositiveOrZero
    private Long rubles;
    @NotNull
    @PositiveOrZero
    private Integer cents;
}

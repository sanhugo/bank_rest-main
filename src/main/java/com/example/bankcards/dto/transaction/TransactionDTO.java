package com.example.bankcards.dto.transaction;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO с информацией для проверки возможности перевода между картами
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Перевод между картами пользователя")
public class TransactionDTO {
    @NotBlank
    @Schema(description="Карта, с которой осуществляется перевод")
    private String outcomingpan;
    @NotBlank
    @Schema(description = "Карта, на которую осуществляется перевод")
    private String incomingpan;
    @PositiveOrZero
    @Schema(description = "Количество рублей, переводимых с карты на карту")
    private Long rubles;
    @PositiveOrZero
    @Schema(description = "Количество копеек, переводимых с карты на карту")
    private Integer cents;
}

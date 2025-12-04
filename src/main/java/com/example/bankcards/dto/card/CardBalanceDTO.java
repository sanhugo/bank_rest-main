package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO для просмотра баланса карты (используется для сверки, можно ли выполнить перевод)
 */

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "Баланс запрашиваемо карты")
public class CardBalanceDTO {
    @NotNull
    @PositiveOrZero
    @Schema(description = "Баланс карты (рубли)")
    private Long rubles;
    @NotNull
    @PositiveOrZero
    @Schema(description = "Баланс карты (копейки)")
    private Integer cents;

}

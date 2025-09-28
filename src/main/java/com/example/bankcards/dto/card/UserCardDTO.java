package com.example.bankcards.dto.card;

import com.example.bankcards.entity.CardState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

/**
 * DTO for {@link com.example.bankcards.entity.Card}
 */
@AllArgsConstructor
@Getter
@Schema(description = "Сущность для отображения карт конкретного пользователя")
public class UserCardDTO {
    @NotBlank
    @Schema(description = "Зашифрованный номер карты")
    private final String encryptedPan;
    @NotBlank
    @Schema(description = "Последние 4 цифры PAN")
    private final String last4;
    @NotNull
    @Schema(description = "Дата окончания срока действия карты")
    private final LocalDate expiryDate;
    @NotNull
    @Schema(description = "Состояние карты")
    private final CardState state;
    @NotNull
    @Schema(description = "Запрашивалась ли блокировка карты?")
    private final Boolean requestedblock;
    @Schema(description = "Баланс (рубли)")
    @NotNull
    private final Long rubles;
    @Schema(description = "Баланс (копейки)")
    @NotNull
    private final Integer cents;
}
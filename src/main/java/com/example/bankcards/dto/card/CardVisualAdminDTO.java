package com.example.bankcards.dto.card;

import com.example.bankcards.entity.CardState;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO для отображения карт пользователей администраторам
 */
@NoArgsConstructor
@Getter
@AllArgsConstructor
@Schema(description = "Сущность для отображения карт всех пользователей")
public class CardVisualAdminDTO{
    @Schema(description = "Зашифрованный номер карты")
    @NotBlank
    private String encryptedPan;
    @Schema(description = "Номер карты")
    @NotBlank
    private String last4;
    @Schema(description = "Логин пользователя")
    @NotBlank
    private String ownerLogin;
    @Schema(description = "Идентификатор пользователя")
    @NotBlank
    private UUID ownerPublicId;
    @NotNull
    @Schema(description = "Срок окончания действия карты")
    private LocalDate expiryDate;
    @NotNull
    @Schema(description = "Состояние карты пользователя")
    private CardState state;
    @Schema(description = "Запрос на блокировку")
    @NotNull
    private Boolean requestedblock;
}
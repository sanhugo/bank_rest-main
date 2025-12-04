package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO зашифрованного номера карты
 */

@Data
@AllArgsConstructor
public class CardPanDTO {
    @NotBlank
    @Schema(description = "Зашифрованный номер карты")
    private String encryptedPan;
}

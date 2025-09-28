package com.example.bankcards.dto.card;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Schema(description = "Класс c зашифрованным номером карты")
public class GeneratedPANDTO {
    @Schema(description = "Зашифрованный номер карты")
    private final String encryptedPan;
    @Schema(description = "Последние 4 цифры номера карты")
    private final String last4;
}
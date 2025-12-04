package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardPanDTO;
import com.example.bankcards.dto.card.CardVisualAdminDTO;
import com.example.bankcards.dto.card.UserCardDTO;
import com.example.bankcards.entity.CardState;
import com.example.bankcards.exception.exceptions.UserNotFoundException;
import com.example.bankcards.service.CardService;
import com.example.bankcards.security.JWTDecrypter;
import com.example.bankcards.util.ValidCardState;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Контроллер для операций с картами (запрос на блокировку, блокировка, создание карты, просмотр карт)
 */

@RestController
@Validated
@RequestMapping("/api/cards")
@Tag(name = "Контроллер карт", description = "Позволяет обрабатывать операции с картами")
public class CardController {
    private final CardService cardService;
    private final JWTDecrypter jwtDecrypter;

    public CardController(CardService cardService, JWTDecrypter jwtDecrypter) {
        this.cardService = cardService;
        this.jwtDecrypter = jwtDecrypter;
    }

    @PostMapping("/add")
    @Operation(
            summary = "Добавление карты пользователя",
            description = "Позволяет завести карту на пользователя"
    )
    public ResponseEntity<String> createCard(@RequestParam String login)
    {
        cardService.addCard(login);
        return ResponseEntity.status(HttpStatus.CREATED).body("Успешно зарегистрирована карта");
    }

    @PutMapping("/request")
    @Operation(
            summary = "Запрос на блокировку карты",
            description = "Позволяет пользователю отправить запрос на блокировку карты"
    )
    public ResponseEntity<String> requestCardForBlock(@RequestBody CardPanDTO cardDto)
    {
        cardService.blockRequest(cardDto);
        return ResponseEntity.status(HttpStatus.OK).body("Success");
    }

    @PutMapping("/blockCard")
    @Operation(
            summary = "Блокировка карты администратором",
            description = "Позволяет заблокировать карту пользователя"
    )
    public ResponseEntity<String> blockCard(@RequestBody @Valid CardPanDTO cardDto)
    {
        cardService.blockRequest(cardDto);
        return ResponseEntity.status(HttpStatus.OK).body("Card blocked");
    }

    @PutMapping("/activate")
    @Operation(
            summary = "Активация карты"
    )
    public ResponseEntity<String> activateCard(CardPanDTO cardPanDTO)
    {
        cardService.activateCard(cardPanDTO);
        return ResponseEntity.status(HttpStatus.OK).body("Card activated");
    }

    @GetMapping("/allcards")
    @Operation(
            summary = "Вывод всех карт",
            description = "Просмотр карт всех пользователей"
    )
    public List<CardVisualAdminDTO> getAllCardList()
    {
        return cardService.getCards();
    }

    @GetMapping("/me")
    @Operation(summary = "Получить карты пользователя",description = "Позволяет просмотреть пользователю информацию о своих картах")
    public Page<UserCardDTO> getUserCards(HttpServletRequest request,
                                          @Parameter(description = "Запрашивалась ли блокировка")
            @RequestParam(required = false) Boolean requestedBlock,

                                          @Parameter(description = "Дата окончания срока действия (yyyy-MM-dd)")
            @RequestParam(required = false) LocalDate expiryDate,
                                          @Parameter(description = "Состояние карты")
            @ValidCardState
            @RequestParam(required = false) CardState state,

                                          @Parameter(description = "Номер страницы (начиная с 0)")
            @Min(value = 0, message="Минимум с нулевой страницы")
            @RequestParam(defaultValue = "0") int page,

                                          @Parameter(description = "Размер страницы")
            @Min(value = 1, message = "Минимум 1")
            @Max(value = 100, message = "Максимум 100")
            @RequestParam(defaultValue = "10") int size
    ) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UserNotFoundException("Пользователь не найден");
        }

        return cardService.getUserCards(jwtDecrypter.getUsername(authHeader.substring(7)), requestedBlock, expiryDate, state, page, size);
    }
}

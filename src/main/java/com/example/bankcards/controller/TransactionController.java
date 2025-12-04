package com.example.bankcards.controller;

import com.example.bankcards.dto.transaction.TransactionDTO;
import com.example.bankcards.exception.exceptions.UserNotFoundException;
import com.example.bankcards.service.TransactionService;
import com.example.bankcards.security.JWTDecrypter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер транзакций по картам
 */

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Контроллер транзакций", description = "Создание переводов между картами пользователя")
public class TransactionController {
    private final TransactionService transactionService;
    private final JWTDecrypter  jwtDecrypter;
    public TransactionController(TransactionService transactionService, JWTDecrypter jwtDecrypter) {
        this.transactionService = transactionService;
        this.jwtDecrypter = jwtDecrypter;
    }
    @PostMapping("/new")
    @Operation(
            summary = "Создание нового перевода"
    )
    public ResponseEntity<String> newTransaction(HttpServletRequest request, @RequestBody TransactionDTO newTransaction)
    {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UserNotFoundException("Пользователь не найден");
        }
        transactionService.newTransaction(newTransaction,jwtDecrypter.getUsername(authHeader.substring(7)));
        return ResponseEntity.status(HttpStatus.CREATED).body("Success");
    }
}

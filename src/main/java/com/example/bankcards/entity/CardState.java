package com.example.bankcards.entity;

import lombok.Getter;

/**
 * Состояния карты
 */
@Getter
public enum CardState {
    INACTIVE("Не активирована"),
    ACTIVE("Активна"),
    BLOCKED("Заблокирована"),
    EXPIRED("Истек срок действия");

    private final String description;

    CardState(String description) {
        this.description = description;
    }
}

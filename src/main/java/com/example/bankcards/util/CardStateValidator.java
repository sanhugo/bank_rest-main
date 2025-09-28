package com.example.bankcards.util;

import com.example.bankcards.entity.CardState;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class CardStateValidator implements ConstraintValidator<ValidCardState, CardState> {
    private Set<CardState> allowedStates;

    @Override
    public void initialize(ValidCardState constraintAnnotation) {
        allowedStates = Set.of(CardState.ACTIVE, CardState.INACTIVE);
    }

    @Override
    public boolean isValid(CardState value, ConstraintValidatorContext context) {
        return value == null || allowedStates.contains(value);
    }
}

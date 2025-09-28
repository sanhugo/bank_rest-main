package com.example.bankcards.util;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardState;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Arrays;

public class CardSpecification {

    public static Specification<Card> belongsToUser(String login) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("login"), login);
    }

    public static Specification<Card> hasRequestedBlock(Boolean requestedBlock) {
        return (root, query, cb) -> {
            if (requestedBlock == null) return cb.conjunction();
            return cb.equal(root.get("requestedblock"), requestedBlock);
        };
    }

    public static Specification<Card> hasExpiryDate(LocalDate expiryDate) {
        return (root, query, cb) -> {
            if (expiryDate == null) return cb.conjunction();
            return cb.equal(root.get("expiryDate"), expiryDate);
        };
    }

    public static Specification<Card> hasState(CardState state) {
        return (root, query, cb) -> {
            var allowedStates = Arrays.asList(CardState.ACTIVE, CardState.INACTIVE);
            if (state == null) {
                return root.get("state").in(allowedStates);
            }
            return cb.and(
                    root.get("state").in(allowedStates),
                    cb.equal(root.get("state"), state)
            );
        };
    }
}

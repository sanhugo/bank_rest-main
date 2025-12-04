package com.example.bankcards.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

/**
 * Последовательность для генерации номеров карт
 */
@Repository
public class PanSequenceDAO { //sequence для генерации PAN (чтобы избежать коллизий и повторений)

    @PersistenceContext
    private EntityManager em;

    public long nextSequence() {
        Object result = em.createNativeQuery("SELECT nextval('pan_seq')").getSingleResult();
        if (result instanceof Number) {
            return ((Number) result).longValue();
        }
        throw new IllegalStateException("Unexpected sequence type: " + result.getClass());
    }
}


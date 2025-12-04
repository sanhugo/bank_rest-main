package com.example.bankcards.repository;

import com.example.bankcards.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий переводов
 */
@Repository
public interface TransactionRepo extends JpaRepository<Transaction,Integer> {
}

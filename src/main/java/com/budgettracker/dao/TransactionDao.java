package com.budgettracker.dao;

import com.budgettracker.model.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionDao {
    Transaction save(Transaction transaction);

    Optional<Transaction> findById(Long id);

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end);

    List<Transaction> findByCategoryId(Long categoryId);

    List<Transaction> findAll();

    Transaction update(Transaction transaction);

    void delete(Long id);
}
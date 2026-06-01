package com.budgettracker.service;

import com.budgettracker.dto.request.TransactionRequest;
import com.budgettracker.model.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionService {
    Transaction create(TransactionRequest request);

    Optional<Transaction> findById(Long id);

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end);

    List<Transaction> findByCategoryId(Long categoryId);

    Transaction update(Long id, TransactionRequest request);

    void delete(Long id);

    String exportToCsv(Long userId);

    byte[] exportToPdf(Long userId);
}
package com.budgettracker.dto.response;

import com.budgettracker.model.Transaction;
import com.budgettracker.model.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDate transactionDate;
    private Long categoryId;

    public static TransactionResponse fromTransaction(Transaction t) {
        TransactionResponse r = new TransactionResponse();
        r.setId(t.getId());
        r.setAmount(t.getAmount());
        r.setType(t.getType());
        r.setDescription(t.getDescription());
        r.setTransactionDate(t.getTransactionDate());
        r.setCategoryId(t.getCategoryId());
        return r;
    }
}
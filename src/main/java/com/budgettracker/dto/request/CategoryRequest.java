package com.budgettracker.dto.request;

import com.budgettracker.model.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryRequest {
    private String name;
    private TransactionType type;
    private Long userId;
}
package com.budgettracker.dto.response;

import com.budgettracker.model.Category;
import com.budgettracker.model.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private TransactionType type;

    public static CategoryResponse fromCategory(Category c) {
        CategoryResponse r = new CategoryResponse();
        r.setId(c.getId());
        r.setName(c.getName());
        r.setType(c.getType());
        return r;
    }
}
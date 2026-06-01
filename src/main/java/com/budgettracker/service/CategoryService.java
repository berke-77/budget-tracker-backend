package com.budgettracker.service;

import com.budgettracker.dto.request.CategoryRequest;
import com.budgettracker.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    Category create(CategoryRequest request);

    Optional<Category> findById(Long id);

    List<Category> findByUserId(Long userId);

    Category update(Long id, CategoryRequest request);

    void delete(Long id);
}
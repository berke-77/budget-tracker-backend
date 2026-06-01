package com.budgettracker.dao;

import com.budgettracker.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {
    Category save(Category category);

    Optional<Category> findById(Long id);

    List<Category> findByUserId(Long userId);

    List<Category> findAll();

    Category update(Category category);

    void delete(Long id);
}
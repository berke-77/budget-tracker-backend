package com.budgettracker.service.impl;

import com.budgettracker.dao.CategoryDao;
import com.budgettracker.dto.request.CategoryRequest;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.Category;
import com.budgettracker.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    @Override
    public Category create(CategoryRequest req) {
        Category category = Category.builder()
                .name(req.getName())
                .type(req.getType())
                .userId(req.getUserId())
                .build();
        return categoryDao.save(category);
    }

    @Override
    public Optional<Category> findById(Long id) {
        return categoryDao.findById(id);
    }

    @Override
    public List<Category> findByUserId(Long userId) {
        return categoryDao.findByUserId(userId);
    }

    @Override
    public Category update(Long id, CategoryRequest req) {
        Category existing = categoryDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı"));
        existing.setName(req.getName());
        existing.setType(req.getType());
        return categoryDao.update(existing);
    }

    @Override
    public void delete(Long id) {
        categoryDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı"));
        categoryDao.delete(id);
    }
}
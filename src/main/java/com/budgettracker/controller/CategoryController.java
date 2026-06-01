package com.budgettracker.controller;

import com.budgettracker.dto.request.CategoryRequest;
import com.budgettracker.dto.response.CategoryResponse;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.Category;
import com.budgettracker.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@RequestBody CategoryRequest request) {
        Category saved = categoryService.create(request);
        return ResponseEntity.created(URI.create("/api/categories/" + saved.getId()))
                .body(CategoryResponse.fromCategory(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findById(@PathVariable Long id) {
        Category c = categoryService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı"));
        return ResponseEntity.ok(CategoryResponse.fromCategory(c));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CategoryResponse>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(categoryService.findByUserId(userId).stream()
                .map(CategoryResponse::fromCategory).collect(Collectors.toList()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(@PathVariable Long id,
                                                   @RequestBody CategoryRequest request) {
        Category updated = categoryService.update(id, request);
        return ResponseEntity.ok(CategoryResponse.fromCategory(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok("Kategori başarıyla silindi");
    }
}
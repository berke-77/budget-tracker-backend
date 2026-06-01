package com.budgettracker.dao.impl;

import com.budgettracker.dao.CategoryDao;
import com.budgettracker.dao.mapper.CategoryRowMapper;
import com.budgettracker.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryDaoImpl implements CategoryDao {

    private static final String SQL_SAVE =
            "INSERT INTO categories (id, name, type, user_id, created_at) " +
                    "VALUES (nextval('categories_id_seq'), ?, ?, ?, ?)";
    private static final String SQL_FIND_BY_ID = "SELECT * FROM categories WHERE id = ?";
    private static final String SQL_FIND_BY_USER = "SELECT * FROM categories WHERE user_id = ?";
    private static final String SQL_FIND_ALL = "SELECT * FROM categories";
    private static final String SQL_UPDATE = "UPDATE categories SET name=?, type=? WHERE id=?";
    private static final String SQL_DELETE = "DELETE FROM categories WHERE id = ?";

    private final JdbcTemplate jdbcTemplate;
    private final CategoryRowMapper categoryRowMapper;

    @Override
    public Category save(Category category) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        try {
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(SQL_SAVE, new String[]{"id"});
                ps.setString(1, category.getName());
                ps.setString(2, category.getType().name());
                ps.setLong(3, category.getUserId());
                ps.setTimestamp(4, Timestamp.valueOf(now));
                return ps;
            }, keyHolder);
        } catch (Exception e) {
            throw new RuntimeException("Kategori kaydedilemedi: " + e.getMessage(), e);
        }
        Number key = keyHolder.getKey();
        if (key != null) category.setId(key.longValue());
        category.setCreatedAt(now);
        return category;
    }

    @Override
    public Optional<Category> findById(Long id) {
        try {
            List<Category> list = jdbcTemplate.query(SQL_FIND_BY_ID, categoryRowMapper, id);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        } catch (Exception e) {
            throw new RuntimeException("Kategori sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Category> findByUserId(Long userId) {
        try {
            return jdbcTemplate.query(SQL_FIND_BY_USER, categoryRowMapper, userId);
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı kategorileri sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Category> findAll() {
        try {
            return jdbcTemplate.query(SQL_FIND_ALL, categoryRowMapper);
        } catch (Exception e) {
            throw new RuntimeException("Kategoriler listelenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public Category update(Category category) {
        try {
            jdbcTemplate.update(SQL_UPDATE,
                    category.getName(),
                    category.getType().name(),
                    category.getId()
            );
            return category;
        } catch (Exception e) {
            throw new RuntimeException("Kategori güncellenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        try {
            jdbcTemplate.update(SQL_DELETE, id);
        } catch (Exception e) {
            throw new RuntimeException("Kategori silinemedi: " + e.getMessage(), e);
        }
    }
}
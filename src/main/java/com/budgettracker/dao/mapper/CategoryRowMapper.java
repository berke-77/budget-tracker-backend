package com.budgettracker.dao.mapper;

import com.budgettracker.model.Category;
import com.budgettracker.model.TransactionType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@Component
public class CategoryRowMapper implements RowMapper<Category> {

    @Override
    public Category mapRow(ResultSet rs, int rowNum) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        category.setType(TransactionType.valueOf(rs.getString("type")));
        category.setUserId(rs.getLong("user_id"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) category.setCreatedAt(createdAt.toLocalDateTime());

        return category;
    }
}
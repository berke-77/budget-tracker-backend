package com.budgettracker.dao.mapper;

import com.budgettracker.model.Transaction;
import com.budgettracker.model.TransactionType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@Component
public class TransactionRowMapper implements RowMapper<Transaction> {

    @Override
    public Transaction mapRow(ResultSet rs, int rowNum) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setType(TransactionType.valueOf(rs.getString("type")));
        t.setDescription(rs.getString("description"));

        Date date = rs.getDate("transaction_date");
        if (date != null) t.setTransactionDate(date.toLocalDate());

        t.setUserId(rs.getLong("user_id"));
        t.setCategoryId(rs.getLong("category_id"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) t.setCreatedAt(createdAt.toLocalDateTime());

        return t;
    }
}
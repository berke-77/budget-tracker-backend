package com.budgettracker.dao.impl;

import com.budgettracker.dao.TransactionDao;
import com.budgettracker.dao.mapper.TransactionRowMapper;
import com.budgettracker.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TransactionDaoImpl implements TransactionDao {

    private static final String SQL_SAVE =
            "INSERT INTO transactions (id, amount, type, description, transaction_date, user_id, category_id, created_at) " +
                    "VALUES (nextval('transactions_id_seq'), ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_FIND_BY_ID = "SELECT * FROM transactions WHERE id = ?";
    private static final String SQL_FIND_BY_USER = "SELECT * FROM transactions WHERE user_id = ?";
    private static final String SQL_FIND_BY_CATEGORY = "SELECT * FROM transactions WHERE category_id = ?";
    private static final String SQL_FIND_ALL = "SELECT * FROM transactions";
    private static final String SQL_FIND_DATE_RANGE =
            "SELECT * FROM transactions WHERE user_id = ? AND transaction_date BETWEEN ? AND ?";
    private static final String SQL_UPDATE =
            "UPDATE transactions SET amount=?, type=?, description=?, transaction_date=?, category_id=? WHERE id=?";
    private static final String SQL_DELETE = "DELETE FROM transactions WHERE id = ?";

    private final JdbcTemplate jdbcTemplate;
    private final TransactionRowMapper transactionRowMapper;

    @Override
    public Transaction save(Transaction t) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        try {
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(SQL_SAVE, new String[]{"id"});
                ps.setBigDecimal(1, t.getAmount());
                ps.setString(2, t.getType().name());
                ps.setString(3, t.getDescription());
                ps.setDate(4, Date.valueOf(t.getTransactionDate()));
                ps.setLong(5, t.getUserId());
                ps.setLong(6, t.getCategoryId());
                ps.setTimestamp(7, Timestamp.valueOf(now));
                return ps;
            }, keyHolder);
        } catch (Exception e) {
            throw new RuntimeException("İşlem kaydedilemedi: " + e.getMessage(), e);
        }
        Number key = keyHolder.getKey();
        if (key != null) t.setId(key.longValue());
        t.setCreatedAt(now);
        return t;
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        try {
            List<Transaction> list = jdbcTemplate.query(SQL_FIND_BY_ID, transactionRowMapper, id);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        } catch (Exception e) {
            throw new RuntimeException("İşlem sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findByUserId(Long userId) {
        try {
            return jdbcTemplate.query(SQL_FIND_BY_USER, transactionRowMapper, userId);
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı işlemleri sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end) {
        try {
            return jdbcTemplate.query(SQL_FIND_DATE_RANGE, transactionRowMapper,
                    userId, Date.valueOf(start), Date.valueOf(end));
        } catch (Exception e) {
            throw new RuntimeException("Tarih aralığında işlemler sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findByCategoryId(Long categoryId) {
        try {
            return jdbcTemplate.query(SQL_FIND_BY_CATEGORY, transactionRowMapper, categoryId);
        } catch (Exception e) {
            throw new RuntimeException("Kategoriye göre işlemler sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> findAll() {
        try {
            return jdbcTemplate.query(SQL_FIND_ALL, transactionRowMapper);
        } catch (Exception e) {
            throw new RuntimeException("İşlemler listelenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public Transaction update(Transaction t) {
        try {
            jdbcTemplate.update(SQL_UPDATE,
                    t.getAmount(),
                    t.getType().name(),
                    t.getDescription(),
                    Date.valueOf(t.getTransactionDate()),
                    t.getCategoryId(),
                    t.getId()
            );
            return t;
        } catch (Exception e) {
            throw new RuntimeException("İşlem güncellenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        try {
            jdbcTemplate.update(SQL_DELETE, id);
        } catch (Exception e) {
            throw new RuntimeException("İşlem silinemedi: " + e.getMessage(), e);
        }
    }
}
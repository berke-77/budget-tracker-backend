package com.budgettracker.dao.impl;

import com.budgettracker.dao.UserDao;
import com.budgettracker.dao.mapper.UserRowMapper;
import com.budgettracker.model.User;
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
public class UserDaoImpl implements UserDao {

    private static final String SQL_SAVE =
            "INSERT INTO users (id, email, password, first_name, last_name, created_at, updated_at) " +
                    "VALUES (nextval('users_id_seq'), ?, ?, ?, ?, ?, ?)";
    private static final String SQL_FIND_BY_ID = "SELECT * FROM users WHERE id = ?";
    private static final String SQL_FIND_BY_EMAIL = "SELECT * FROM users WHERE email = ?";
    private static final String SQL_FIND_ALL = "SELECT * FROM users";
    private static final String SQL_UPDATE =
            "UPDATE users SET email=?, password=?, first_name=?, last_name=?, updated_at=? WHERE id=?";
    private static final String SQL_DELETE = "DELETE FROM users WHERE id = ?";
    private static final String SQL_EXISTS_EMAIL = "SELECT COUNT(*) FROM users WHERE email = ?";

    private final JdbcTemplate jdbcTemplate;
    private final UserRowMapper userRowMapper;

    @Override
    public User save(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        try {
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(SQL_SAVE, new String[]{"id"});
                ps.setString(1, user.getEmail());
                ps.setString(2, user.getPassword());
                ps.setString(3, user.getFirstName());
                ps.setString(4, user.getLastName());
                ps.setTimestamp(5, Timestamp.valueOf(now));
                ps.setTimestamp(6, Timestamp.valueOf(now));
                return ps;
            }, keyHolder);
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı kaydedilemedi: " + e.getMessage(), e);
        }
        Number key = keyHolder.getKey();
        if (key != null) user.setId(key.longValue());
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        try {
            List<User> list = jdbcTemplate.query(SQL_FIND_BY_ID, userRowMapper, id);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            List<User> list = jdbcTemplate.query(SQL_FIND_BY_EMAIL, userRowMapper, email);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        } catch (Exception e) {
            throw new RuntimeException("Email ile kullanıcı sorgulanamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() {
        try {
            return jdbcTemplate.query(SQL_FIND_ALL, userRowMapper);
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcılar listelenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public User update(User user) {
        try {
            jdbcTemplate.update(SQL_UPDATE,
                    user.getEmail(),
                    user.getPassword(),
                    user.getFirstName(),
                    user.getLastName(),
                    Timestamp.valueOf(LocalDateTime.now()),
                    user.getId()
            );
            return user;
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı güncellenemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        try {
            jdbcTemplate.update(SQL_DELETE, id);
        } catch (Exception e) {
            throw new RuntimeException("Kullanıcı silinemedi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try {
            Integer count = jdbcTemplate.queryForObject(SQL_EXISTS_EMAIL, Integer.class, email);
            return count != null && count > 0;
        } catch (Exception e) {
            throw new RuntimeException("Email kontrolü yapılamadı: " + e.getMessage(), e);
        }
    }
}
package com.budgettracker.service.impl;

import com.budgettracker.dao.UserDao;
import com.budgettracker.dto.request.RegisterRequest;
import com.budgettracker.dto.request.UpdateUserRequest;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.User;
import com.budgettracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User register(RegisterRequest req) {
        if (userDao.existsByEmail(req.getEmail()))
            throw new RuntimeException("Bu email zaten kayıtlı");
        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .build();
        return userDao.save(user);
    }

    @Override
    public User login(String email, String password) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        if (!passwordEncoder.matches(password, user.getPassword()))
            throw new RuntimeException("Şifre yanlış");
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    public User update(Long id, UpdateUserRequest req) {
        User existing = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        existing.setEmail(req.getEmail());
        existing.setFirstName(req.getFirstName());
        existing.setLastName(req.getLastName());
        if (req.getPassword() != null && !req.getPassword().isBlank())
            existing.setPassword(passwordEncoder.encode(req.getPassword()));
        return userDao.update(existing);
    }

    @Override
    public void delete(Long id) {
        userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        userDao.delete(id);
    }
}
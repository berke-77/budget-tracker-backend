package com.budgettracker.service;

import com.budgettracker.dto.request.RegisterRequest;
import com.budgettracker.dto.request.UpdateUserRequest;
import com.budgettracker.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User register(RegisterRequest request);

    User login(String email, String password);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    User update(Long id, UpdateUserRequest request);

    void delete(Long id);
}
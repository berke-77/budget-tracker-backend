package com.budgettracker.controller;

import com.budgettracker.dto.request.LoginRequest;
import com.budgettracker.dto.request.RegisterRequest;
import com.budgettracker.dto.request.UpdateUserRequest;
import com.budgettracker.dto.response.UserResponse;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.User;
import com.budgettracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return ResponseEntity.created(URI.create("/api/users/" + user.getId()))
                .body(UserResponse.fromUser(user));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(UserResponse.fromUser(
                userService.login(request.getEmail(), request.getPassword())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));
        return ResponseEntity.ok(UserResponse.fromUser(user));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> findAll() {
        return ResponseEntity.ok(userService.findAll()
                .stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id,
                                               @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(UserResponse.fromUser(userService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok("Kullanıcı başarıyla silindi");
    }
}
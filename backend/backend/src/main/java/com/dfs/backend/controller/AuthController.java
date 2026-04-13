package com.dfs.backend.controller;

import com.dfs.backend.dto.AuthResponse;
import com.dfs.backend.dto.LoginRequest;
import com.dfs.backend.dto.RegisterRequest;
import com.dfs.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Quick test endpoint to verify JWT is working
    @GetMapping("/me")
    public ResponseEntity<String> me() {
        return ResponseEntity.ok("JWT is working! You are authenticated.");
    }
}
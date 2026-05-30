package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.LoginRequest;
import com.fitness.fitness_app.dto.request.RegisterRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.dto.response.AuthResponse;
import com.fitness.fitness_app.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register
     * Inscription d'un nouvel utilisateur
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Inscription réussie", response));
    }

    /**
     * POST /api/auth/login
     * Connexion avec email/mot de passe
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Connexion réussie", response));
    }
}

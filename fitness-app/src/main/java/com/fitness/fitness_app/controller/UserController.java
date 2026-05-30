package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.ChangePasswordRequest;
import com.fitness.fitness_app.dto.request.UpdateProfileRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.dto.response.UserResponse;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * GET /api/users/me
     * Récupérer son profil
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(user.getId())));
    }

    /**
     * PUT /api/users/me
     * Mettre à jour son profil
     */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profil mis à jour", userService.updateProfile(user.getId(), request)));
    }

    /**
     * PUT /api/users/me/password
     * Changer son mot de passe
     */
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User user,
            @RequestBody ChangePasswordRequest request) {
        userService.changePassword(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Mot de passe modifié", null));
    }

    /**
     * DELETE /api/users/me
     * Supprimer son compte
     */
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@AuthenticationPrincipal User user) {
        userService.deleteAccount(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Compte supprimé", null));
    }
}

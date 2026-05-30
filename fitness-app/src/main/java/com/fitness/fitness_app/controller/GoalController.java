package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.GoalRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.dto.response.GoalResponse;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    /**
     * POST /api/goals
     * Créer un objectif personnalisé
     */
    @PostMapping
    public ResponseEntity<ApiResponse<GoalResponse>> create(
            @AuthenticationPrincipal User user,
            @RequestBody GoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Objectif créé", goalService.create(user.getId(), request)));
    }

    /**
     * GET /api/goals
     * Liste de tous les objectifs
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getAll(user.getId())));
    }

    /**
     * GET /api/goals/{id}
     * Détail d'un objectif
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalResponse>> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(goalService.getById(user.getId(), id)));
    }

    /**
     * PUT /api/goals/{id}
     * Modifier un objectif
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalResponse>> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody GoalRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Objectif mis à jour", goalService.update(user.getId(), id, request)));
    }

    /**
     * PATCH /api/goals/{id}/progress
     * Mettre à jour la progression d'un objectif
     */
    @PatchMapping("/{id}/progress")
    public ResponseEntity<ApiResponse<GoalResponse>> updateProgress(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {
        Double value = body.get("value");
        if (value == null) return ResponseEntity.badRequest().body(ApiResponse.error("'value' requis"));
        return ResponseEntity.ok(ApiResponse.success("Progression mise à jour", goalService.updateProgress(user.getId(), id, value)));
    }

    /**
     * DELETE /api/goals/{id}
     * Supprimer un objectif
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        goalService.delete(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Objectif supprimé", null));
    }
}

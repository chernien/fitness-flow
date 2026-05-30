package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.InjuryRequest;
import com.fitness.fitness_app.dto.request.RecoveryLogRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.Injury;
import com.fitness.fitness_app.entity.RecoveryLog;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.RecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recovery")
@RequiredArgsConstructor
public class RecoveryController {

    private final RecoveryService recoveryService;

    /**
     * POST /api/recovery/logs
     * Enregistrer un suivi de récupération (sommeil, FC repos, stress...)
     */
    @PostMapping("/logs")
    public ResponseEntity<ApiResponse<RecoveryLog>> createLog(
            @AuthenticationPrincipal User user,
            @RequestBody RecoveryLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Journal de récupération enregistré",
                        recoveryService.createLog(user.getId(), request)));
    }

    /**
     * GET /api/recovery/logs
     * Historique des logs de récupération
     */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<RecoveryLog>>> getLogs(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recoveryService.getLogs(user.getId())));
    }

    /**
     * PUT /api/recovery/logs/{id}
     * Modifier un log de récupération
     */
    @PutMapping("/logs/{id}")
    public ResponseEntity<ApiResponse<RecoveryLog>> updateLog(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody RecoveryLogRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Log mis à jour",
                recoveryService.updateLog(user.getId(), id, request)));
    }

    /**
     * POST /api/recovery/injuries
     * Enregistrer une blessure ou douleur
     */
    @PostMapping("/injuries")
    public ResponseEntity<ApiResponse<Injury>> createInjury(
            @AuthenticationPrincipal User user,
            @RequestBody InjuryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Blessure enregistrée",
                        recoveryService.createInjury(user.getId(), request)));
    }

    /**
     * GET /api/recovery/injuries
     * Liste des blessures
     */
    @GetMapping("/injuries")
    public ResponseEntity<ApiResponse<List<Injury>>> getInjuries(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(recoveryService.getInjuries(user.getId())));
    }

    /**
     * PATCH /api/recovery/injuries/{id}/resolve
     * Marquer une blessure comme guérie
     */
    @PatchMapping("/injuries/{id}/resolve")
    public ResponseEntity<ApiResponse<Injury>> resolveInjury(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Blessure marquée comme guérie",
                recoveryService.resolveInjury(user.getId(), id)));
    }
}

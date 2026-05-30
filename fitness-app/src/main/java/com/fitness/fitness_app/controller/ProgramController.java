package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.TrainingProgram;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.UserProgram;
import com.fitness.fitness_app.entity.enums.DifficultyLevel;
import com.fitness.fitness_app.entity.enums.ProgramType;
import com.fitness.fitness_app.service.ProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;

    /**
     * GET /api/programs
     * Liste des programmes disponibles (perte de poids, prise de muscle, prépa course...)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TrainingProgram>>> getAll(
            @RequestParam(required = false) ProgramType type,
            @RequestParam(required = false) DifficultyLevel level) {
        return ResponseEntity.ok(ApiResponse.success(programService.getAllPrograms(type, level)));
    }

    /**
     * GET /api/programs/{id}
     * Détail d'un programme
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainingProgram>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(programService.getProgramById(id)));
    }

    /**
     * POST /api/programs/{id}/enroll
     * S'inscrire à un programme
     */
    @PostMapping("/{id}/enroll")
    public ResponseEntity<ApiResponse<UserProgram>> enroll(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Inscription réussie", programService.enrollUser(user.getId(), id)));
    }

    /**
     * GET /api/programs/my
     * Mes programmes actifs
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<UserProgram>>> getMyPrograms(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(programService.getUserPrograms(user.getId())));
    }

    /**
     * PATCH /api/programs/my/{userProgramId}
     * Personnaliser/avancer dans un programme
     */
    @PatchMapping("/my/{userProgramId}")
    public ResponseEntity<ApiResponse<UserProgram>> updateProgress(
            @AuthenticationPrincipal User user,
            @PathVariable Long userProgramId,
            @RequestBody Map<String, Object> body) {
        Integer week = body.containsKey("currentWeek") ? (Integer) body.get("currentWeek") : null;
        Integer day = body.containsKey("currentDay") ? (Integer) body.get("currentDay") : null;
        String custom = body.containsKey("customizations") ? (String) body.get("customizations") : null;
        return ResponseEntity.ok(ApiResponse.success("Programme mis à jour",
                programService.updateProgress(user.getId(), userProgramId, week, day, custom)));
    }
}

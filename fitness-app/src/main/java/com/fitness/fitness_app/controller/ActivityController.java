package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.ActivityRequest;
import com.fitness.fitness_app.dto.request.CaloriePredictionRequest;
import com.fitness.fitness_app.dto.response.ActivityResponse;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.ActivityType;
import com.fitness.fitness_app.service.ActivityService;
import com.fitness.fitness_app.service.CaloriePredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final CaloriePredictionService caloriePredictionService;

    /**
     * POST /api/activities/predict-calories
     * Estimer les calories brûlées via le modèle d'IA (service Python).
     * Le sexe, l'âge, la taille et le poids viennent du profil connecté.
     */
    @PostMapping("/predict-calories")
    public ResponseEntity<ApiResponse<Double>> predictCalories(
            @AuthenticationPrincipal User user,
            @RequestBody CaloriePredictionRequest request) {
        double calories = caloriePredictionService.predict(user, request);
        return ResponseEntity.ok(ApiResponse.success("Estimation calculée", calories));
    }

    /**
     * POST /api/activities
     * Enregistrer une activité sportive manuellement
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ActivityResponse>> create(
            @AuthenticationPrincipal User user,
            @RequestBody ActivityRequest request) {
        ActivityResponse response = activityService.create(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Activité enregistrée", response));
    }

    /**
     * GET /api/activities
     * Historique des activités avec filtres (type, période)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ActivityResponse>>> getAll(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) ActivityType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        List<ActivityResponse> activities = activityService.getAll(user.getId(), type, from, to);
        return ResponseEntity.ok(ApiResponse.success(activities));
    }

    /**
     * GET /api/activities/{id}
     * Détail d'une activité
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ActivityResponse>> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(activityService.getById(user.getId(), id)));
    }

    /**
     * PUT /api/activities/{id}
     * Modifier une activité
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ActivityResponse>> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody ActivityRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Activité mise à jour", activityService.update(user.getId(), id, request)));
    }

    /**
     * DELETE /api/activities/{id}
     * Supprimer une activité
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        activityService.delete(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Activité supprimée", null));
    }
}

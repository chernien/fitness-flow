package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.MealRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.dto.response.NutritionSummaryResponse;
import com.fitness.fitness_app.entity.FoodItem;
import com.fitness.fitness_app.entity.Meal;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.NutritionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    /**
     * POST /api/nutrition/meals
     * Enregistrer un repas avec calories et macronutriments
     */
    @PostMapping("/meals")
    public ResponseEntity<ApiResponse<Meal>> createMeal(
            @AuthenticationPrincipal User user,
            @RequestBody MealRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Repas enregistré", nutritionService.createMeal(user.getId(), request)));
    }

    /**
     * GET /api/nutrition/meals?date=2024-01-01
     * Repas du jour
     */
    @GetMapping("/meals")
    public ResponseEntity<ApiResponse<List<Meal>>> getMeals(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(nutritionService.getMealsByDate(user.getId(), targetDate)));
    }

    /**
     * GET /api/nutrition/meals/history?from=&to=
     * Historique des repas sur une période
     */
    @GetMapping("/meals/history")
    public ResponseEntity<ApiResponse<List<Meal>>> getMealHistory(
            @AuthenticationPrincipal User user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(nutritionService.getMealsByPeriod(user.getId(), from, to)));
    }

    /**
     * GET /api/nutrition/summary?date=2024-01-01
     * Résumé nutritionnel journalier (calories, protéines, glucides, lipides)
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<NutritionSummaryResponse>> getDailySummary(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(nutritionService.getDailySummary(user.getId(), targetDate)));
    }

    /**
     * DELETE /api/nutrition/meals/{id}
     * Supprimer un repas
     */
    @DeleteMapping("/meals/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMeal(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        nutritionService.deleteMeal(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Repas supprimé", null));
    }

    /**
     * GET /api/food-items?name=pomme
     * Rechercher des aliments dans la base de données
     */
    @GetMapping("/food-items")
    public ResponseEntity<ApiResponse<List<FoodItem>>> searchFoodItems(
            @RequestParam(required = false) String name) {
        List<FoodItem> items = name != null
                ? nutritionService.searchFoodItems(name)
                : nutritionService.getAllFoodItems();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    /**
     * POST /api/food-items
     * Ajouter un aliment à la base de données
     */
    @PostMapping("/food-items")
    public ResponseEntity<ApiResponse<FoodItem>> createFoodItem(@RequestBody FoodItem foodItem) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Aliment ajouté", nutritionService.createFoodItem(foodItem)));
    }
}

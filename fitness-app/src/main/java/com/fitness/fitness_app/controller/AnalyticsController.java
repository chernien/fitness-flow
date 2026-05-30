package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.dto.response.PerformanceStatsResponse;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * GET /api/analytics/performance?period=week|month|year
     * Statistiques globales de performance (calories, distance, durée, graphiques)
     */
    @GetMapping("/performance")
    public ResponseEntity<ApiResponse<PerformanceStatsResponse>> getPerformance(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getStats(user.getId(), period)));
    }

    /**
     * GET /api/analytics/compare?period1=week&period2=month
     * Comparer les performances entre deux périodes
     */
    @GetMapping("/compare")
    public ResponseEntity<ApiResponse<PerformanceStatsResponse>> compare(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "week") String period1,
            @RequestParam(defaultValue = "month") String period2) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.compare(user.getId(), period1, period2)));
    }
}

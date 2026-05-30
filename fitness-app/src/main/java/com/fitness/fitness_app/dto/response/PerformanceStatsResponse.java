package com.fitness.fitness_app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class PerformanceStatsResponse {
    private Long totalActivities;
    private Double totalDistanceKm;
    private Integer totalCaloriesBurned;
    private Integer totalDurationMinutes;
    private Double averageSpeedKmh;
    private Integer averageHeartRate;
    private String period;
    private Map<String, Long> activitiesByType;
    private Map<String, Double> distanceByType;
}

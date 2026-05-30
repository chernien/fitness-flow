package com.fitness.fitness_app.dto.response;

import com.fitness.fitness_app.entity.Activity;
import com.fitness.fitness_app.entity.enums.ActivityType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ActivityResponse {
    private Long id;
    private Long userId;
    private ActivityType type;
    private Integer durationMinutes;
    private Double distanceKm;
    private Integer caloriesBurned;
    private Double averageSpeedKmh;
    private Integer averageHeartRate;
    private Integer averageCadence;
    private String notes;
    private LocalDateTime activityDate;
    private Boolean fromSensor;
    private LocalDateTime createdAt;

    public static ActivityResponse from(Activity a) {
        return ActivityResponse.builder()
                .id(a.getId())
                .userId(a.getUser().getId())
                .type(a.getType())
                .durationMinutes(a.getDurationMinutes())
                .distanceKm(a.getDistanceKm())
                .caloriesBurned(a.getCaloriesBurned())
                .averageSpeedKmh(a.getAverageSpeedKmh())
                .averageHeartRate(a.getAverageHeartRate())
                .averageCadence(a.getAverageCadence())
                .notes(a.getNotes())
                .activityDate(a.getActivityDate())
                .fromSensor(a.getFromSensor())
                .createdAt(a.getCreatedAt())
                .build();
    }
}

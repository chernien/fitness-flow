package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.ActivityType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityRequest {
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
}

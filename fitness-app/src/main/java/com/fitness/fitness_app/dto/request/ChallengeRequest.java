package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.ActivityType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ChallengeRequest {
    private String name;
    private String description;
    private ActivityType activityType;
    private Double targetValue;
    private String unit;
    private LocalDate startDate;
    private LocalDate endDate;
}

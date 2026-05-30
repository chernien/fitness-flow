package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.GoalType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class GoalRequest {
    private GoalType type;
    private String title;
    private String description;
    private Double targetValue;
    private String unit;
    private LocalDate startDate;
    private LocalDate endDate;
}

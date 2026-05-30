package com.fitness.fitness_app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class NutritionSummaryResponse {
    private LocalDate date;
    private Double totalCalories;
    private Double totalProteins;
    private Double totalCarbs;
    private Double totalFats;
}

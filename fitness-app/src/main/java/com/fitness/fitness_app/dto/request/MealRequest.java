package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.MealType;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class MealRequest {
    private MealType mealType;
    private LocalDate mealDate;
    private String name;
    private String notes;
    private Double totalCalories;
    private Double totalProteins;
    private Double totalCarbs;
    private Double totalFats;
    private List<MealItemRequest> items;

    @Data
    public static class MealItemRequest {
        private Long foodItemId;
        private Double quantityGrams;
    }
}

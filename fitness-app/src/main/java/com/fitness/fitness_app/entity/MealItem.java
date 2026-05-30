package com.fitness.fitness_app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "meal_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meal_id", nullable = false)
    private Meal meal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private Double quantityGrams;

    private Double calories;
    private Double proteins;
    private Double carbs;
    private Double fats;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (foodItem != null && quantityGrams != null) {
            double factor = quantityGrams / 100.0;
            calories  = foodItem.getCaloriesPer100g()  != null ? foodItem.getCaloriesPer100g()  * factor : 0;
            proteins  = foodItem.getProteinsPer100g()  != null ? foodItem.getProteinsPer100g()  * factor : 0;
            carbs     = foodItem.getCarbsPer100g()     != null ? foodItem.getCarbsPer100g()     * factor : 0;
            fats      = foodItem.getFatsPer100g()      != null ? foodItem.getFatsPer100g()      * factor : 0;
        }
    }
}

package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.MealItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MealItemRepository extends JpaRepository<MealItem, Long> {
    List<MealItem> findByMealId(Long mealId);
    void deleteByMealId(Long mealId);
}

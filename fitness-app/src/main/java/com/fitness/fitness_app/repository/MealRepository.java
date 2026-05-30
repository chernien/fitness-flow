package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Meal;
import com.fitness.fitness_app.entity.enums.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByUserIdAndMealDateOrderByMealTypeAsc(Long userId, LocalDate date);
    List<Meal> findByUserIdAndMealDateBetweenOrderByMealDateDesc(Long userId, LocalDate start, LocalDate end);
    List<Meal> findByUserIdAndMealType(Long userId, MealType mealType);

    @Query("SELECT SUM(m.totalCalories) FROM Meal m WHERE m.user.id = :userId AND m.mealDate = :date")
    Double sumCaloriesByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT SUM(m.totalProteins) FROM Meal m WHERE m.user.id = :userId AND m.mealDate = :date")
    Double sumProteinsByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT SUM(m.totalCarbs) FROM Meal m WHERE m.user.id = :userId AND m.mealDate = :date")
    Double sumCarbsByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT SUM(m.totalFats) FROM Meal m WHERE m.user.id = :userId AND m.mealDate = :date")
    Double sumFatsByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);
}
